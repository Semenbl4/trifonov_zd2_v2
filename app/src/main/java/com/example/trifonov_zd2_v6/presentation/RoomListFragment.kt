package com.example.trifonov_zd2_v6.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.trifonov_zd2_v6.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RoomListFragment : Fragment() {
    private lateinit var tvLogs: TextView
    private lateinit var db: AppDatabase

    private lateinit var etDeleteId: EditText
    private lateinit var btnDelete: Button
    private lateinit var btnBack: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_menu_list, container, false)
        tvLogs = view.findViewById(R.id.tvLogs)
        etDeleteId = view.findViewById<EditText>(R.id.etDeleteId)
        btnDelete = view.findViewById<Button>(R.id.btnDelete)
        btnBack = view.findViewById<Button>(R.id.btnBackFromRoom)

        db = AppDatabase.getDatabase(requireContext())
        loadLogs()

        btnDelete.setOnClickListener {
            val idStr = etDeleteId.text.toString()
            if (idStr.isNotBlank()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    db.relaxDao().deleteLogById(idStr.toInt())
                    loadLogs()
                    withContext(Dispatchers.Main) { etDeleteId.text.clear() }
                }
            }
        }

        btnBack.setOnClickListener { (requireActivity() as MainActivity).replaceFragment(MenuFragment()) }
        return view
    }

    private fun loadLogs() {
        lifecycleScope.launch(Dispatchers.IO) {
            val list = db.relaxDao().getAllLogs()
            val sb = StringBuilder()
            list.forEach { sb.append("ID: ${it.id} | ${it.title} - ${it.minutes} мин.\n") }
            withContext(Dispatchers.Main) {
                tvLogs.text = if (sb.isEmpty()) "История пуста" else sb.toString()
            }
        }
    }
}