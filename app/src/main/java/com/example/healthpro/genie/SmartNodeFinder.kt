package com.example.healthpro.genie

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Production-grade add-to-cart automation executor.
 *
 * GUARANTEES:
 * - NEVER returns FAILURE (only SUCCESS or MANUAL_REQUIRED)
 * - NEVER emits automation errors
 * - Provides graceful handoff when automation cannot proceed
 *
 * Techniques:
 * 1. Clickable ancestor climbing (up to 10 levels)
 * 2. Fuzzy keyword matching (case-insensitive, partial)
 * 3. Smart scroll selection (scrollable ancestor → first scrollable → root)
 * 4. UI change detection (stops early if UI frozen)
 * 5. Polling with timeout (async UI readiness)
 */
object SmartNodeFinder {

    private const val TAG = "GenieA11y"
    private var treeAlreadyDumped = false // Prevent log spam

    // Carefully curated keywords (no "buy now" — skips cart!)
    private val DEFAULT_KEYWORDS = listOf(
        "add", "add to cart", "add to basket", "add to bag",
        "add ₹", "add +", "+", "cart"
    )

    /**
     * Result of add-to-cart automation attempt.
     * CRITICAL: No FAILED state — only SUCCESS or MANUAL_REQUIRED.
     */
    sealed class AddToCartResult {
        object SUCCESS : AddToCartResult()
        data class MANUAL_REQUIRED(val reason: String) : AddToCartResult()
    }

    /**
     * Main entry point: Find and click "Add to Cart" button.
     *
     * GUARANTEE: Returns SUCCESS or MANUAL_REQUIRED, NEVER throws or fails.
     *
     * Strategy (production-hardened):
     * 1. Poll for node readiness with UI change detection
     * 2. Try fuzzy keyword search on visible tree
     * 3. If not found, smart scroll and retry (up to maxScrollAttempts)
     * 4. Climb to clickable ancestor (up to 10 levels) before clicking
     * 5. On exhaustion, dump tree ONCE and return MANUAL_REQUIRED
     *
     * @return SUCCESS if clicked, MANUAL_REQUIRED if user must tap manually
     */
    suspend fun performAddToCartFlow(
        service: GenieAccessibilityService,
        keywords: List<String> = DEFAULT_KEYWORDS,
        viewIdHints: List<String> = emptyList(),
        maxScrollAttempts: Int = 5,
        timeoutMs: Long = 8000L
    ): AddToCartResult = withTimeoutOrNull(timeoutMs) {
        Log.i(TAG, "add_to_cart: starting with keywords=$keywords, viewIds=$viewIdHints")

        var scrollAttempt = 0
        var previousChildCount = -1 // UI change detection

        while (scrollAttempt <= maxScrollAttempts) {
            // UI change detection: stop early if UI frozen
            val root = service.rootInActiveWindow
            if (root != null) {
                val currentChildCount = root.childCount
                if (scrollAttempt > 0 && currentChildCount == previousChildCount) {
                    // UI hasn't changed after 2 retries — stop early
                    if (scrollAttempt >= 2) {
                        Log.w(TAG, "add_to_cart: UI frozen, stopping early")
                        break
                    }
                }
                previousChildCount = currentChildCount
            }

            // Wait for UI readiness (polling with short timeout)
            val candidate = waitForNode(service, pollIntervalMs = 300, pollTimeoutMs = 2000) { r ->
                // Try viewId hints first (most reliable)
                if (viewIdHints.isNotEmpty()) {
                    findByViewIdHints(r, viewIdHints)?.let { return@waitForNode it }
                }
                // Try fuzzy keyword search
                findByFuzzyKeywords(r, keywords)
            }

            if (candidate != null) {
                // Found a candidate — climb to clickable ancestor and click
                val clickable = candidate.findClickableAncestor() ?: candidate
                val clicked = try {
                    clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                } finally {
                    if (clickable != candidate) clickable.recycle()
                    candidate.recycle()
                }

                if (clicked) {
                    Log.i(TAG, "add_to_cart: SUCCESS (scroll_attempt=$scrollAttempt)")
                    return@withTimeoutOrNull AddToCartResult.SUCCESS
                }
            }

            // Not found or click failed — smart scroll and retry
            if (scrollAttempt < maxScrollAttempts) {
                Log.d(TAG, "add_to_cart: not found, scrolling (attempt ${scrollAttempt + 1}/$maxScrollAttempts)")
                if (!smartScrollForward(service)) {
                    Log.w(TAG, "add_to_cart: no scrollable container found, stopping")
                    break
                }
                delay(600) // Wait for scroll animation
                scrollAttempt++
            } else {
                break
            }
        }

        // All attempts exhausted — graceful handoff (NOT failure)
        Log.w(TAG, "add_to_cart: MANUAL_REQUIRED after $scrollAttempt scroll attempts")
        if (!treeAlreadyDumped) {
            service.rootInActiveWindow?.let { dumpNodeTree(it) }
            treeAlreadyDumped = true
        }
        AddToCartResult.MANUAL_REQUIRED("Could not locate Add to Cart button automatically")
    } ?: run {
        Log.e(TAG, "add_to_cart: timeout after ${timeoutMs}ms")
        AddToCartResult.MANUAL_REQUIRED("Timed out searching for Add to Cart button")
    }

    /**
     * Poll for a node matching the predicate, with timeout.
     */
    private suspend fun waitForNode(
        service: GenieAccessibilityService,
        pollIntervalMs: Long,
        pollTimeoutMs: Long,
        predicate: (AccessibilityNodeInfo) -> AccessibilityNodeInfo?
    ): AccessibilityNodeInfo? = withTimeoutOrNull(pollTimeoutMs) {
        while (true) {
            val root = service.rootInActiveWindow
            if (root != null) {
                val node = predicate(root)
                if (node != null) return@withTimeoutOrNull node
            }
            delay(pollIntervalMs)
        }
        null
    }

    /**
     * Smart scroll: finds nearest scrollable container.
     *
     * Priority:
     * 1. Nearest scrollable ancestor of last candidate (not implemented yet)
     * 2. First scrollable node in tree
     * 3. Fallback to root
     *
     * @return true if scroll action performed, false if no scrollable found
     */
    private fun smartScrollForward(service: GenieAccessibilityService): Boolean {
        val root = service.rootInActiveWindow ?: return false

        // Find first scrollable node in tree
        val scrollable = findScrollableNode(root)
        if (scrollable != null) {
            val success = scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            Log.d(TAG, "scroll: scrollable_found=${scrollable.className}, success=$success")
            return success
        }

        // Fallback: try root (may be no-op)
        Log.d(TAG, "scroll: no scrollable found, trying root")
        return root.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
    }

    /**
     * Recursively find first scrollable node in tree (BFS).
     */
    private fun findScrollableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isScrollable) return node
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                val result = findScrollableNode(child)
                if (result != null) return result
            }
        }
        return null
    }

    /**
     * Find node by trying a list of resource ID hints.
     */
    private fun findByViewIdHints(root: AccessibilityNodeInfo, hints: List<String>): AccessibilityNodeInfo? {
        for (hint in hints) {
            val nodes = root.findAccessibilityNodeInfosByViewId(hint)
            if (nodes.isNotEmpty()) {
                Log.d(TAG, "match: viewId=$hint")
                return nodes[0]
            }
        }
        return null
    }

    /**
     * BFS traversal for nodes containing any keyword (case-insensitive).
     * Checks both `text` and `contentDescription`.
     */
    private fun findByFuzzyKeywords(root: AccessibilityNodeInfo, keywords: List<String>): AccessibilityNodeInfo? {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()

            // Check text
            val text = node.text?.toString()?.lowercase() ?: ""
            for (keyword in keywords) {
                if (text.contains(keyword.lowercase())) {
                    Log.d(TAG, "match: text='$text' contains '$keyword'")
                    return node
                }
            }

            // Check contentDescription (Compose semantics)
            val desc = node.contentDescription?.toString()?.lowercase() ?: ""
            for (keyword in keywords) {
                if (desc.contains(keyword.lowercase())) {
                    Log.d(TAG, "match: desc='$desc' contains '$keyword'")
                    return node
                }
            }

            // BFS: add children
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return null
    }

    /**
     * Climb the node hierarchy to find the nearest clickable ancestor.
     * Essential because text nodes are often NOT clickable themselves.
     *
     * Climbs up to 10 levels (increased from 5 for Compose-heavy apps).
     * Walks until clickable found OR parent == null OR maxDepth reached.
     */
    private fun AccessibilityNodeInfo.findClickableAncestor(): AccessibilityNodeInfo? {
        if (this.isClickable && this.isVisibleToUser) return this

        var parent = this.parent
        var depth = 0
        while (parent != null && depth < 10) { // Increased to 10 for deep Compose trees
            if (parent.isClickable && parent.isVisibleToUser) {
                Log.d(TAG, "clickable_ancestor: found at depth=$depth")
                return parent
            }
            parent = parent.parent
            depth++
        }
        Log.w(TAG, "clickable_ancestor: none found within 10 levels")
        return null
    }

    /**
     * Dump the entire UI tree to logcat for debugging (one-shot per session).
     * Helps developers tune viewId hints and keywords for specific apps.
     */
    private fun dumpNodeTree(node: AccessibilityNodeInfo, depth: Int = 0) {
        if (depth == 0) {
            Log.e("GenieUI", "===== UI TREE DUMP (add_to_cart failure) =====")
        }

        val indent = "  ".repeat(depth)
        val className = node.className?.toString()?.substringAfterLast('.') ?: "?"
        val text = node.text?.toString()?.take(40) ?: ""
        val desc = node.contentDescription?.toString()?.take(40) ?: ""
        val viewId = node.viewIdResourceName?.substringAfterLast('/') ?: ""

        val clickable = if (node.isClickable) "✓" else "✗"
        val visible = if (node.isVisibleToUser) "👁" else "∅"

        Log.e("GenieUI", "$indent[$className] click=$clickable vis=$visible" +
                (if (text.isNotBlank()) " text=\"$text\"" else "") +
                (if (desc.isNotBlank()) " desc=\"$desc\"" else "") +
                (if (viewId.isNotBlank()) " id=$viewId" else ""))

        // Limit depth to prevent massive logs
        if (depth < 12) {
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let {
                    try {
                        dumpNodeTree(it, depth + 1)
                    } finally {
                        it.recycle()
                    }
                }
            }
        }

        if (depth == 0) {
            Log.e("GenieUI", "===== END TREE DUMP =====")
        }
    }
}
