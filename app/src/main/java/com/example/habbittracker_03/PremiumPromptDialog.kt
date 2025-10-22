package com.example.habbittracker_03

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.google.android.material.button.MaterialButton

class PremiumPromptDialog : DialogFragment() {

    // Style the dialog to use the custom layout and span the screen width
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the custom layout
        return inflater.inflate(R.layout.activity_dialog_premium_prompt, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBuyPremium: MaterialButton = view.findViewById(R.id.btnBuyPremium)
        val btnBuyLater: MaterialButton = view.findViewById(R.id.btnBuyLater)

        // Button 1: Buy Premium
        btnBuyPremium.setOnClickListener {
            // TODO: Replace with navigation to your actual subscription/billing page
            Toast.makeText(context, "Navigating to Premium purchase...", Toast.LENGTH_SHORT).show()
            dismiss() // Close the dialog
        }

        // Button 2: Buy Later
        btnBuyLater.setOnClickListener {
            Toast.makeText(context, "You can upgrade anytime!", Toast.LENGTH_SHORT).show()
            dismiss() // Close the dialog
        }
    }
}