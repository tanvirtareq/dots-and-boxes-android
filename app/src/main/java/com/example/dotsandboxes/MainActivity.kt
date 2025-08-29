package com.example.dotsandboxes

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), GameView.OnTurnChangedListener {
    private lateinit var turnIndicator: TextView
    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById<GameView>(R.id.game_view)
        turnIndicator = findViewById<TextView>(R.id.turn_indicator)
        val restartButton = findViewById<Button>(R.id.restart_button)

        val isSinglePlayer = intent.getBooleanExtra("isSinglePlayer", false)
        gameView.setSinglePlayer(isSinglePlayer)

        gameView.setOnTurnChangedListener(this)
        restartButton.setOnClickListener {
            gameView.restartGame()
        }
    }

    override fun onTurnChanged(player: Int) {
        turnIndicator.text = "Player $player Turn"
    }

    override fun onGameOver(scores: IntArray) {
        val winner = if (scores[0] > scores[1]) {
            "Player 1 Wins!"
        } else if (scores[1] > scores[0]) {
            "Player 2 Wins!"
        } else {
            "It's a Draw!"
        }
        turnIndicator.text = winner
    }
}
