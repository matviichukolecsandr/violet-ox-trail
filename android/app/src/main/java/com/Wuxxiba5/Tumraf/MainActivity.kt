package com.Wuxxiba5.Tumraf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.Wuxxiba5.Tumraf.core.di.ServiceLocator
import com.Wuxxiba5.Tumraf.core.theme.AppTheme
import com.Wuxxiba5.Tumraf.presentation.app.AppRoot

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ServiceLocator.init(applicationContext)
        setContent {
            AppTheme {
                AppRoot()
            }
        }
    }
}
