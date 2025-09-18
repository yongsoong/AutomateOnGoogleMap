package com.example.automateongooglemap.platform

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.viewbinding.ViewBinding
import com.example.automateongooglemap.MainActivity
import com.example.automateongooglemap.util.livedata.autoCleared

abstract class BaseFragment<VB : ViewBinding, VM : ViewModel> : Fragment() {

    private val mainActivity by lazy { activity as? MainActivity }
    abstract val viewModel: VM?

    abstract fun onCreateViewBinding(inflater: LayoutInflater, container: ViewGroup?): VB

    var viewBinding: VB by autoCleared()

    override fun onAttach(context: Context) {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onAttach"))
        super.onAttach(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onCreate"))
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View? {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onCreateView"))
        viewBinding = onCreateViewBinding(inflater, container)
        return viewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onViewCreated"))
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onStart() {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onStart"))
        super.onStart()
    }

    override fun onResume() {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onResume"))
        super.onResume()
    }

    override fun onPause() {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onPause"))
        super.onPause()
    }

    override fun onStop() {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onStop"))
        super.onStop()
    }

    override fun onDestroyView() {
        Log.d(LIFECYCLE_TAG,("${this::class.simpleName} onDestroyView"))
        super.onDestroyView()
    }

    override fun onDestroy() {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onDestroy"))
        super.onDestroy()
    }

    override fun onDetach() {
        Log.d(LIFECYCLE_TAG, ("${this::class.simpleName} onDetach"))
        super.onDetach()
    }

    companion object {
        private const val LIFECYCLE_TAG = "FragmentLifecycle"
    }
}