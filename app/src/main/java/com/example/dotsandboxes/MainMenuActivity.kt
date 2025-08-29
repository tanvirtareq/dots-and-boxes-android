package com.example.dotsandboxes

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainMenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        val twoPlayerButton = findViewById<Button>(R.id.two_player_button)
        twoPlayerButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("isSinglePlayer", false)
            startActivity(intent)
        }

        val onePlayerButton = findViewById<Button>(R.id.one_player_button)
        onePlayerButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("isSinglePlayer", true)
            startActivity(intent)
        }
    }
}
