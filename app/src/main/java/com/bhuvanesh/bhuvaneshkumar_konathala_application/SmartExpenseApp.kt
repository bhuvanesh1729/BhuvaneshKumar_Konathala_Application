package com.bhuvanesh.bhuvaneshkumar_konathala_application

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import com.bhuvanesh.bhuvaneshkumar_konathala_application.data.seed.DataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@HiltAndroidApp
class SmartExpenseApp : Application()
