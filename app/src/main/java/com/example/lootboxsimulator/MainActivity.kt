package com.example.lootboxsimulator

import android.os.Bundle
import android.widget.* // Added this so it knows what Buttons and TextViews are
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Keeping your edge-to-edge boilerplate intact
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- OUR LOOT BOX LOGIC STARTS HERE ---

        // Linking UI to code
        val etBatchSize = findViewById<EditText>(R.id.etBatchSize)
        val switchGrindMode = findViewById<Switch>(R.id.switchGrindMode)
        val btnRunSimulation = findViewById<Button>(R.id.btnRunSimulation)
        val tvConsole = findViewById<TextView>(R.id.tvConsole)

        btnRunSimulation.setOnClickListener {

            // Using StringBuilder because regular string addition (+)
            // inside a huge loop can make the app crash or lag.
            val logOutput = java.lang.StringBuilder()

            // Check if Grind Mode is on
            if (switchGrindMode.isChecked) {
                // --- WHILE LOOP (GRIND MODE) ---
                var attempts = 0
                var gotLegendary = false

                logOutput.append("--- GRIND MODE ACTIVATED ---\n\n")

                while (!gotLegendary) {
                    attempts++
                    val item = getLoot()
                    logOutput.append("Roll $attempts: $item\n")

                    if (item.contains("Legendary")) {
                        gotLegendary = true
                    }
                }

                logOutput.append("\nDone! Took $attempts tries to get the Ferrari.")

            } else {
                // --- FOR LOOP (NORMAL BATCH MODE) ---
                val inputStr = etBatchSize.text.toString()

                // Catching empty input so the app doesn't crash
                if (inputStr.isEmpty()) {
                    Toast.makeText(this, "Please enter a number first!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val rolls = inputStr.toIntOrNull()

                // Just in case they enter 0 or something weird
                if (rolls == null || rolls <= 0) {
                    Toast.makeText(this, "Number needs to be higher than 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                logOutput.append("--- ROLLING $rolls TIMES ---\n\n")

                for (i in 1..rolls) {
                    logOutput.append("Roll $i: ${getLoot()}\n")
                }
            }

            // Print everything to the screen at the very end
            tvConsole.text = logOutput.toString()
        }
    }

    // Helper method for the RNG logic so the main button click doesn't get too messy
    private fun getLoot(): String {
        val chance = (1..100).random()

        // Using a when statement as required by the assignment
        return when (chance) {
            in 1..60 -> "Common (Soggy Boot)"
            in 61..85 -> "Rare (Steel Broadsword)"
            in 86..96 -> "Epic (Amulet of Arrogance)"
            in 97..100 -> "Legendary (The CTO's Golden Ferrari)"
            else -> "Error" // Failsafe, shouldn't trigger anyway
        }
    }
}