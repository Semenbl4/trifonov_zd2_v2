package com.example.trifonov_zd2_v6.presentation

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL

class FormApiFragment : Fragment() {

    private lateinit var tvQuote: TextView
    private lateinit var btnLoadApi: Button
    private lateinit var etTitle: EditText
    private lateinit var etMinutes: EditText
    private lateinit var btnSaveRoom: Button
    private lateinit var btnBack: Button
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_form_api, container, false)
        tvQuote = view.findViewById(R.id.tvQuote)
        btnLoadApi = view.findViewById(R.id.btnLoadApi)
        etTitle = view.findViewById(R.id.etTitle)
        etMinutes = view.findViewById(R.id.etMinutes)
        btnSaveRoom = view.findViewById(R.id.btnSaveRoom)
        btnBack = view.findViewById(R.id.btnBackFromForm)

        val db = AppDatabase.getDatabase(requireContext())

        btnLoadApi.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val response = URL("https://zenquotes.io/api/random").readText()
                    val quote = JSONArray(response).getJSONObject(0).getString("q")
                    withContext(Dispatchers.Main) { tvQuote.text = quote }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) { tvQuote.text = "Ошибка сети!" }
                }
            }
        }

        btnSaveRoom.setOnClickListener {
            val title = etTitle.text.toString()
            val mins = etMinutes.text.toString()
            if (title.isBlank() || mins.isBlank()) {
                Toast.makeText(requireContext(), "Пустые поля!", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch(Dispatchers.IO) {
                    db.relaxDao().insertLog(RelaxLog(title = title, minutes = mins.toInt()))
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Добавлено!", Toast.LENGTH_SHORT).show()
                        etTitle.text.clear()
                        etMinutes.text.clear()
                    }
                }
            }
        }

        btnBack.setOnClickListener { (requireActivity() as MainActivity).replaceFragment(MenuFragment()) }
        return view
    }
}