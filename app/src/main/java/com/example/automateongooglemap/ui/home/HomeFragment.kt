package com.example.automateongooglemap.ui.home

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.automateongooglemap.databinding.FragmentHomeBinding
import com.example.automateongooglemap.platform.BaseFragment
import com.example.automateongooglemap.service.MapAccessibilityService
import org.koin.androidx.viewmodel.ext.android.viewModel


class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {

    companion object {
        const val TAG = "HomeFragment"
        fun newInstance() = HomeFragment()
    }

    private var toastText: String? = ""

    override val viewModel: HomeViewModel by viewModel()

    override fun onCreateViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentHomeBinding {
        return FragmentHomeBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initViewModel()
    }

    override fun onResume() {
        super.onResume()
        initViewModel()
        val prefs = requireContext().getSharedPreferences("prefs", MODE_PRIVATE)
        toastText = prefs.getString("display_text", "")
        if(toastText?.isNotEmpty() == true) {
            Toast.makeText(requireContext(), toastText, Toast.LENGTH_SHORT).show()
            prefs.edit().clear().apply()
            toastText = ""
        }
    }

    private fun initViewModel() = with(viewModel) {
        viewModel.isAccessibilityServiceEnabled(MapAccessibilityService::class.java, requireContext())

        isServiceEnabledLiveData.observe(viewLifecycleOwner) {
            viewBinding.btnGoogleMapsDisable.visibility = if (!it) View.VISIBLE else View.GONE
            viewBinding.btnGoogleMaps.isEnabled = it
        }
    }

    private fun initViews() {
        viewBinding.btnSetting.setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Unable to open Accessibility settings",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewBinding.btnGoogleMaps.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setPackage("com.google.android.apps.maps")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK and Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Unable to open Google Maps, make sure the app was installed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewBinding.btnGoogleMapsDisable.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Please enable the Accessibility Setting first.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}