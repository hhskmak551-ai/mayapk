package com.notein.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.notein.app.ui.MainViewModel
import com.notein.app.ui.NoteinApp

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteinApp(viewModel = viewModel)
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.lockAllSessionNotes()
    }
}
