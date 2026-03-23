package com.example.myapplication.ui.auth

import android.content.Intent
import android.net.Uri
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

class RegisterFragment : Fragment(R.layout.fragment_register) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val email = view.findViewById<EditText>(R.id.etRegisterEmail)
        val password = view.findViewById<EditText>(R.id.etRegisterPassword)
        val confirm = view.findViewById<EditText>(R.id.etRegisterPasswordConfirm)
        val button = view.findViewById<Button>(R.id.btnCreateAccount)
        val error = view.findViewById<TextView>(R.id.tvRegisterError)
        val vkButton = view.findViewById<View>(R.id.btnVkRegister)
        val okButton = view.findViewById<View>(R.id.btnOkRegister)

        fun validate(): Boolean {
            val emailValue = email.text.toString().trim()
            val passValue = password.text.toString()
            val confirmValue = confirm.text.toString()
            val validEmail = isValidEmail(emailValue)
            val validPassword = passValue.length >= 6
            val samePassword = passValue == confirmValue
            val valid = validEmail && validPassword && samePassword
            button.isEnabled = valid
            error.isVisible = !valid && confirmValue.isNotEmpty()
            error.text = when {
                !validEmail -> getString(R.string.error_invalid_email)
                !validPassword -> getString(R.string.error_password_short)
                !samePassword -> getString(R.string.error_password_mismatch)
                else -> ""
            }
            return valid
        }

        email.doAfterTextChanged { validate() }
        password.doAfterTextChanged { validate() }
        confirm.doAfterTextChanged { validate() }

        button.setOnClickListener {
            if (validate()) {
                findNavController().navigate(R.id.action_registerFragment_to_homeFragment)
            }
        }

        view.findViewById<TextView>(R.id.tvBackToLoginFromRegister).setOnClickListener {
            findNavController().navigateUp()
        }

        vkButton.setOnClickListener { openExternal("https://vk.com/") }
        okButton.setOnClickListener { openExternal("https://ok.ru/") }

        validate()
    }

    private fun isValidEmail(value: String): Boolean {
        val noCyrillic = value.matches(Regex("^[a-zA-Z0-9@._+-]+$"))
        val validMask = android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()
        return noCyrillic && validMask
    }

    private fun openExternal(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
