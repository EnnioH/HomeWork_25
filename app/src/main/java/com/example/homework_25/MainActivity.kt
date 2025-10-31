package com.example.homework_25

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {

    private lateinit var mapImageView: ImageView
    private lateinit var lottieAnimation: LottieAnimationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        loadImageWithGlide()
        setupClickListeners()
    }

    private fun initializeViews() {
        mapImageView = findViewById(R.id.mapImageView)
        lottieAnimation = findViewById(R.id.lottieAnimation)
    }

    private fun loadImageWithGlide() {
        // Загрузка красивой картинки карты с Unsplash
        Glide.with(this)
            .load("https://images.unsplash.com/photo-1526778548025-fa2f459cd5c1?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80")
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_error)
            .centerCrop()
            .into(mapImageView)

        // Запуск Lottie анимации
        lottieAnimation.setAnimation(R.raw.map_animation)
        lottieAnimation.playAnimation()
        lottieAnimation.loop(true)
    }

    private fun setupClickListeners() {
        mapImageView.setOnClickListener {
            openMapsActivity()
        }
    }

    private fun openMapsActivity() {
        val intent = Intent(this, MapsActivity::class.java)
        startActivity(intent)
    }
}