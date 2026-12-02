package com.example.trifonov_zd2_v6.presentation

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.trifonov_zd2_v6.R
import com.google.gson.Gson

class MenuFragment : Fragment() {

    private lateinit var tvWelcome: TextView
    private lateinit var btnToForm: Button
    private lateinit var btnToRoom: Button
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_menu, container, false)
        tvWelcome = view.findViewById(R.id.tvWelcome)
        btnToForm = view.findViewById(R.id.btnToForm)
        btnToRoom = view.findViewById(R.id.btnToRoom)

        val sharedPref = requireActivity().getSharedPreferences("RelaxPrefs", Context.MODE_PRIVATE)
        val jsonStr = sharedPref.getString("user_data", "")
        if (!jsonStr.isNullOrBlank()) {
            val profile = Gson().fromJson(jsonStr, UserJsonProfile::class.java)
            tvWelcome.text = "Привет, ${profile.username}!"
        }

        btnToForm.setOnClickListener { (requireActivity() as MainActivity).replaceFragment(FormApiFragment()) }
        btnToRoom.setOnClickListener { (requireActivity() as MainActivity).replaceFragment(RoomListFragment()) }
        return view
    }
}