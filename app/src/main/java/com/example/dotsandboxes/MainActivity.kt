package com.example.dotsandboxes

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), GameView.OnTurnChangedListener {
    private lateinit var turnIndicator: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val gameView = findViewById<GameView>(R.id.game_view)
        turnIndicator = findViewById<TextView>(R.id.turn_indicator)

        gameView.setOnTurnChangedListener(this)
    }

    override fun onTurnChanged(player: Int) {
        turnIndicator.text = "Player $player Turn"
    }
}
