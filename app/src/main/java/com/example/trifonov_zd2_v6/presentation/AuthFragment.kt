package com.example.trifonov_zd2_v6.presentation

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.trifonov_zd2_v6.R
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_auth, container, false)
        val tvTitle = view.findViewById<TextView>(R.id.tvAuthTitle)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etPin = view.findViewById<EditText>(R.id.etPin)
        val btnAuth = view.findViewById<Button>(R.id.btnAuth)

        val sharedPref = requireActivity().getSharedPreferences("RelaxPrefs", Context.MODE_PRIVATE)
        val db = AppDatabase.getDatabase(requireContext())

        // Проверяем, существует ли уже зарегистрированный пользователь
        val savedJson = sharedPref.getString("user_data", "")
        val isRegistered = !savedJson.isNullOrBlank()

        if (isRegistered) {
            tvTitle.text = "Введите ПИН-код"
            etName.visibility = View.GONE
            btnAuth.text = "Войти"
        } else {
            tvTitle.text = "Регистрация профиля"
            etName.visibility = View.VISIBLE
            btnAuth.text = "Создать"
        }

        btnAuth.setOnClickListener {
            val pin = etPin.text.toString()

            if (pin.length < 4) {
                Toast.makeText(requireContext(), "ПИН должен быть от 4 цифр!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isRegistered) {
                val profile = Gson().fromJson(savedJson, UserJsonProfile::class.java)

                val savedPin = sharedPref.getString("user_pin", "1234")

                if (pin == savedPin) {
                    (requireActivity() as MainActivity).replaceFragment(MenuFragment())
                } else {
                    Toast.makeText(requireContext(), "Неверный ПИН-код!", Toast.LENGTH_SHORT).show()
                    etPin.text.clear()
                }
            } else {
                val name = etName.text.toString()
                if (name.isBlank()) {
                    Toast.makeText(requireContext(), "Заполните имя!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val jsonStr = Gson().toJson(UserJsonProfile(name))
                sharedPref.edit().putString("user_data", jsonStr).putString("user_pin", pin).apply()
                lifecycleScope.launch(Dispatchers.IO) {
                    db.clearAllTables() // Полностью стирает старые логи Room
                    withContext(Dispatchers.Main) {
                        (requireActivity() as MainActivity).replaceFragment(MenuFragment())
                    }
                }
            }
        }
        return view
    }
}