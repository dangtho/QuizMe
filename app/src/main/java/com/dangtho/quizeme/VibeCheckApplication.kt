package com.dangtho.quizeme

import android.app.Application

class VibeCheckApplication : Application() {
    val container: VibeCheckContainer by lazy { VibeCheckContainer(this) }
}
