package com.example.myapplication.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myapplication.R

class ResetPasswordFragment : Fragment(R.layout.fragment_reset_password) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val email = view.findViewById<EditText>(R.id.etResetEmail)
        val password = view.findViewById<EditText>(R.id.etResetPassword)
        val confirm = view.findViewById<EditText>(R.id.etResetPasswordConfirm)
        val button = view.findViewById<Button>(R.id.btnSavePassword)
        val success = view.findViewById<TextView>(R.id.tvPasswordSaved)

        fun validate(): Boolean {
            val emailValue = email.text.toString().trim()
            val passValue = password.text.toString()
            val confirmValue = confirm.text.toString()
            val validEmail = isValidEmail(emailValue)
            val validPassword = passValue.length >= 6
            val samePassword = passValue == confirmValue
            val valid = validEmail && validPassword && samePassword
            button.isEnabled = valid
            return valid
        }

        email.doAfterTextChanged { validate() }
        password.doAfterTextChanged { validate() }
        confirm.doAfterTextChanged { validate() }

        button.setOnClickListener {
            if (validate()) {
                success.isVisible = true
                view.postDelayed({ findNavController().navigateUp() }, 700)
            }
        }

        view.findViewById<TextView>(R.id.tvBackToLoginFromReset).setOnClickListener {
            findNavController().navigateUp()
        }

        validate()
    }

    private fun isValidEmail(value: String): Boolean {
        val noCyrillic = value.matches(Regex("^[a-zA-Z0-9@._+-]+$"))
        val validMask = android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()
        return noCyrillic && validMask
    }
}
