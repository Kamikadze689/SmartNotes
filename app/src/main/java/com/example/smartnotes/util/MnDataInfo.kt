package com.example.smartnotes.util

import com.example.smartnotes.R
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MnDataInfo : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mn_data)  

         
        try {
            initDataController()
        } catch (e: Exception) {
            e.printStackTrace()
            finish()  
        }
    }

    private fun initDataController() {
         
         
    }
}