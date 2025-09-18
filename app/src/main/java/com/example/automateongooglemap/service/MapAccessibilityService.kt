package com.example.automateongooglemap.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.automateongooglemap.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import android.widget.Toast
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MapAccessibilityService : AccessibilityService() {

    private enum class MapState {
        OPEN,
        FIND_SEARCH_BAR,
        INPUT,
        CLICK_FIRST_SEARCH_RESULT_THAT_CONTAINS_SPECIFIC_WORD,
        CLICK_FIRST_IMAGE,
        DISPLAY_IMAGE_DETAIL,
        END
    }

    private var currentState = MapState.OPEN
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var lastMapsEventTime: Long = 0L
    private val SESSION_TIMEOUT_MS = 6000L

    private val LOGTAG = "MapService"

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            packageNames = arrayOf("com.google.android.apps.maps")
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
        }
        serviceInfo = info

        lastMapsEventTime = 0L
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val eventPackage = event?.packageName?.toString() ?: return
        val currentTime = System.currentTimeMillis()

        if (eventPackage != "com.google.android.apps.maps")
            return
        else {
            val sessionExpired = (currentTime - lastMapsEventTime) > SESSION_TIMEOUT_MS
            if (sessionExpired) {
                currentState = MapState.OPEN
                Log.d(LOGTAG, "Session Expired. Reset state to OPEN-> OPEN (sessionExpired=$sessionExpired)")
            }
            lastMapsEventTime = currentTime
        }

//        Log.d("TTTTT", currentState.toString())
        when (currentState) {
            MapState.OPEN -> {
                serviceScope.launch {
                    delay(1600)
                    currentState = MapState.FIND_SEARCH_BAR
                    tapOnSearchBar()
                }
            }

            else -> {}
        }
    }

    private fun scheduleResetFromEnd() {
        serviceScope.launch {
            performGlobalAction(GLOBAL_ACTION_BACK)
            delay(800)
            performGlobalAction(GLOBAL_ACTION_BACK)
            delay(800)
            performGlobalAction(GLOBAL_ACTION_BACK)
            delay(800)
            performGlobalAction(GLOBAL_ACTION_BACK)
            delay(1500)

            if (currentState == MapState.END) {
                currentState = MapState.OPEN
                Log.d(LOGTAG, "Reset state to OPEN")
            }
        }
    }

    private fun tapOnSearchBar() {
        val root = rootInActiveWindow ?: return

        val allEditTextNodes = ArrayList<AccessibilityNodeInfo>()

        findSearchBarByClass(root, "android.widget.EditText", allEditTextNodes)

        if (allEditTextNodes.isNotEmpty()) {
            allEditTextNodes[0].performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Log.d(LOGTAG, "Search bar clicked")

            serviceScope.launch {
                delay(1600)
                currentState = MapState.INPUT
                inputTextInSearchBar(getString(R.string.txt_kl_eco_city))
            }
        } else {
            Log.d(LOGTAG, "Search Bar Not found")
        }

    }

    private fun inputTextInSearchBar(searchText: String) {
        val root = rootInActiveWindow ?: return

        val searchBar = root.findAccessibilityNodeInfosByViewId("com.google.android.apps.maps:id/search_omnibox_edit_text")

        if (searchBar.isNotEmpty()) {
            val args = Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    searchText
                )
            }

            searchBar[0].performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            Log.d(LOGTAG, "Input text: $searchText")

            serviceScope.launch {
                delay(1600)
                currentState = MapState.CLICK_FIRST_SEARCH_RESULT_THAT_CONTAINS_SPECIFIC_WORD
                clickFirstSearchResultThatContainsSpecificWord(getString(R.string.txt_kl_eco_city_menara_2))
            }

        } else {
            Log.d(LOGTAG, "Search EditText not found")
        }
    }

    private fun clickFirstSearchResultThatContainsSpecificWord(target: String) {
        val root = rootInActiveWindow ?: return

        val results = root.findAccessibilityNodeInfosByText(target)

        if (results.isNotEmpty()) {
            for (result in results) {
                var targetResult: AccessibilityNodeInfo? = result
                while (targetResult != null && !targetResult.isClickable) {
                    targetResult = targetResult.parent
                }
                if (targetResult != null && targetResult.isClickable && targetResult.className != "android.widget.EditText") {
                    targetResult.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    Log.d(LOGTAG, "Clicked result: $target")

                    currentState = MapState.CLICK_FIRST_IMAGE

                    serviceScope.launch {
                        delay(1600)
                        clickFirstImage()
                    }

                    return
                }
            }
            Log.d(LOGTAG, "Found nodes with text but cannot click: $target")

        } else {
            Log.d(LOGTAG, "Result not found: $target")
        }
    }

    private fun clickFirstImage() {
        val root = rootInActiveWindow ?: return

        val allImageNodes = ArrayList<AccessibilityNodeInfo>()

        findImageViewByClass(root, "android.widget.ImageView", allImageNodes)

        if (allImageNodes.isNotEmpty()) {
            allImageNodes[0].performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Log.d(LOGTAG, "Click first image")

            serviceScope.launch {
                delay(1600)
                currentState = MapState.DISPLAY_IMAGE_DETAIL
                getImageDetails()
            }

        } else {
            Log.d(LOGTAG, "Image Not found")
        }
    }

    private fun getImageDetails() {
        val root = rootInActiveWindow ?: return

        val textNodes = mutableListOf<AccessibilityNodeInfo>()
        findTextViews(root, textNodes)

        if (textNodes.isNotEmpty()) {
            val text1 = textNodes.first().text?.toString() ?: ""
            val text2 = textNodes[1].text?.toString() ?: ""
            val detailText = text1 + text2

            val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
            prefs.edit().putString("display_text", detailText).apply()

            currentState = MapState.END
            scheduleResetFromEnd()

            Log.d("MAPS", "Get image detail: $detailText")
        } else {
            Log.d("MAPS", "No text nodes found")
        }
    }

    private fun findSearchBarByClass(root: AccessibilityNodeInfo?, className: String, allEditTextNodes: MutableList<AccessibilityNodeInfo>) {
        if(root == null) return

        if(root.className != null &&
            root.className == className &&
            root.isFocusable &&
            root.contentDescription?.contains(getString(R.string.txt_search), true) == true) {
            allEditTextNodes.add(root)
        }
        for (i in 0 until root.childCount) {
            findSearchBarByClass(root.getChild(i), className, allEditTextNodes)
        }
    }

    private fun findImageViewByClass(root: AccessibilityNodeInfo?, className: String, allImageNodes: MutableList<AccessibilityNodeInfo>) {
        if(root == null) return

        if(root.className != null &&
            root.className == className &&
            root.isClickable ) {
            allImageNodes.add(root)
        }
        for (i in 0 until root.childCount) {
            findImageViewByClass(root.getChild(i), className, allImageNodes)
        }
    }

    private fun findTextViews(root: AccessibilityNodeInfo?, result: MutableList<AccessibilityNodeInfo>) {
        if (root == null) return

        if (root.className == "android.widget.TextView" && !root.text.isNullOrEmpty()) {
            result.add(root)
        }

        for (i in 0 until root.childCount) {
            findTextViews(root.getChild(i), result)
        }
    }

//    private fun printNodeTree(node: AccessibilityNodeInfo?, indent: String = "") {
//        if (node == null) return
//
//        Log.d("NODETREE", "$indent class=${node.className}, text=${node.text}")
//
//        for (i in 0 until node.childCount) {
//            printNodeTree(node.getChild(i), "$indent  ")
//        }
//    }

    override fun onInterrupt() {
        Log.d(LOGTAG, "Accessibility Service Interrupted")
    }
}