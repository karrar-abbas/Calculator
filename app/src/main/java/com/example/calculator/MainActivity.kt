package com.example.calculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.calculator.databinding.ActivityMainBinding
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private val expressionBuilder = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        callBacks()
    }

    fun callBacks() {
        binding.plusButton.setOnClickListener { appendToExpression("+") }
        binding.minButton.setOnClickListener { appendToExpression("-") }
        binding.mulButton.setOnClickListener { appendToExpression("*") }
        binding.divButton.setOnClickListener { appendToExpression("/") }
        binding.dotButton.setOnClickListener { appendToExpression(".") }
        binding.percentButton.setOnClickListener { appendToExpression("%") }
        binding.acButton.setOnClickListener { clearInput() }
        binding.plusMinButton.setOnClickListener { toggleSign() }
        binding.backspaceButton.setOnClickListener { backspace() }
        binding.resultButton.setOnClickListener { calculateResult() }
    }

    private fun clearInput() {
        expressionBuilder.clear()
        binding.resultText.text = ""
    }

    private fun toggleSign() {
        if (expressionBuilder.isNotEmpty()) {
            val expr = expressionBuilder.toString()
            if (expr.startsWith("-")) {
                expressionBuilder.deleteCharAt(0)
            } else {
                expressionBuilder.insert(0, "-")
            }
            binding.resultText.text = expressionBuilder.toString()
        }
    }

    private fun backspace() {
        if (expressionBuilder.isNotEmpty()) {
            expressionBuilder.deleteCharAt(expressionBuilder.length - 1)
            binding.resultText.text = expressionBuilder.toString()
        }
    }


    fun onClickNumber(v: View) {
        val newDigit = (v as Button).text.toString()
        appendToExpression(newDigit)
    }

    private fun appendToExpression(value: String) {
        if (expressionBuilder.isNotEmpty()) {
            val lastChar = expressionBuilder.last()
            if ("+-*/%".contains(lastChar) && "+-*/%".contains(value)) {
                expressionBuilder.setCharAt(expressionBuilder.length - 1, value[0])
            } else {
                expressionBuilder.append(value)
            }
        } else {
            expressionBuilder.append(value)
        }
        binding.resultText.text = expressionBuilder.toString()
    }

    private fun calculateResult() {
        if (checkResultIsNotEqualToOperation()) {
            try {
                val expr = expressionBuilder.toString()
                val result = ExpressionBuilder(expr).build().evaluate()
                displayResult(result)
            } catch (e: Exception) {
                binding.resultText.text = ERROR_MESSAGE
            }

        }
    }

    private fun checkResultIsNotEqualToOperation(): Boolean {
        return expressionBuilder.toString() != binding.operation.text.toString()
    }

    private fun displayResult(result: Double) {
        val displayResult = if (result % 1 == 0.0) {
            result.toInt().toString()
        } else {
            result.toString()
        }
        binding.resultText.text = displayResult
        binding.operation.text = expressionBuilder.toString()
        expressionBuilder.clear()
        expressionBuilder.append(displayResult)
    }

    private companion object {
        private const val ERROR_MESSAGE = "wrong input"
    }
}