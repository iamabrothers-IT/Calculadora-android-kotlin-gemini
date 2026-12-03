package com.exemplo.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
                color = Color(0xFF1E1E1E)
            ) {
                CalculadoraSimplesApp()
            }
        }
    }
}

@Composable
fun CalculadoraSimplesApp() {
    var expressao by remember { mutableStateOf("") }
    var visor by remember { mutableStateOf("0") }
    var limpouErro by remember { mutableStateOf(false) }

    val operadores = setOf('+', '-', '*', '/')

    fun atualizarVisor() {
        visor = if (expressao.isEmpty()) "0" else expressao
    }

    fun mostrarErro(mensagem: String) {
        visor = mensagem
        expressao = ""
        limpouErro = true
    }

    fun aoClicar(valor: String) {
        if (limpouErro && valor != "C") {
            limpouErro = false
        }

        when (valor) {
            "C" -> {
                expressao = ""
                limpouErro = false
                atualizarVisor()
            }

            "⌫" -> {
                if (expressao.isNotEmpty()) {
                    expressao = expressao.dropLast(1)
                    atualizarVisor()
                }
            }

            "=" -> {
                if (expressao.isEmpty()) return
                try {
                    val resultado = avaliarExpressao(expressao)
                    expressao = formatarNumero(resultado)
                    atualizarVisor()
                } catch (_: ArithmeticException) {
                    mostrarErro("Divisão por 0")
                } catch (_: Exception) {
                    mostrarErro("Erro")
                }
            }

            "%" -> {
                if (expressao.isNotEmpty()) {
                    try {
                        val valorAtual = avaliarExpressao(expressao)
                        val percentual = valorAtual.divide(BigDecimal("100"), MathContext.DECIMAL64)
                        expressao = formatarNumero(percentual)
                        atualizarVisor()
                    } catch (_: ArithmeticException) {
                        mostrarErro("Divisão por 0")
                    } catch (_: Exception) {
                        mostrarErro("Erro")
                    }
                }
            }

            else -> {
                val charClicado = valor.firstOrNull() ?: return
                if (charClicado in operadores) {
                    if (expressao.isEmpty() || expressao.last() in operadores) {
                        return
                    }
                }
                expressao += valor
                atualizarVisor()
            }
        }
    }

    val linhasBotoes = listOf(
        listOf("C", "⌫", "%", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f)
                .background(Color(0xFF2D2D2D), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = visor,
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineLarge
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.72f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            linhasBotoes.forEach { linha ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    linha.forEach { texto ->
                        val peso = if (texto == "0") 2f else 1f
                        val corFundo = when (texto) {
                            "/", "*", "-", "+", "=" -> Color(0xFF0067C0)
                            "C", "⌫", "%" -> Color(0xFF4A4A4A)
                            else -> Color(0xFF3A3A3A)
                        }

                        Button(
                            onClick = { aoClicar(texto) },
                            modifier = Modifier
                                .weight(peso)
                                .height(64.dp)
                                .fillMaxSize(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = corFundo,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = texto,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun avaliarExpressao(expr: String): BigDecimal {
    val tokens = mutableListOf<String>()
    val numeroAtual = StringBuilder()

    for ((index, ch) in expr.withIndex()) {
        val ehMenosUnario = ch == '-' && (index == 0 || expr[index - 1] in setOf('+', '-', '*', '/'))
        if (ch.isDigit() || ch == '.' || ehMenosUnario) {
            numeroAtual.append(ch)
        } else if (ch in setOf('+', '-', '*', '/')) {
            if (numeroAtual.isEmpty() || numeroAtual.toString() == "-") {
                throw IllegalArgumentException("Expressão inválida")
            }
            tokens.add(numeroAtual.toString())
            numeroAtual.clear()
            tokens.add(ch.toString())
        } else {
            throw IllegalArgumentException("Caractere inválido")
        }
    }

    if (numeroAtual.isEmpty() || numeroAtual.toString() == "-") {
        throw IllegalArgumentException("Expressão incompleta")
    }
    tokens.add(numeroAtual.toString())

    val posMultiplicacaoDivisao = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
        val token = tokens[i]
        if (token == "*" || token == "/") {
            val esquerda = BigDecimal(posMultiplicacaoDivisao.removeAt(posMultiplicacaoDivisao.lastIndex))
            val direita = BigDecimal(tokens[i + 1])
            val resultado = if (token == "*") {
                esquerda.multiply(direita, MathContext.DECIMAL64)
            } else {
                if (direita.compareTo(BigDecimal.ZERO) == 0) {
                    throw ArithmeticException("Divisão por zero")
                }
                esquerda.divide(direita, MathContext.DECIMAL64)
            }
            posMultiplicacaoDivisao.add(resultado.toPlainString())
            i += 2
        } else {
            posMultiplicacaoDivisao.add(token)
            i += 1
        }
    }

    var total = BigDecimal(posMultiplicacaoDivisao[0])
    var j = 1
    while (j < posMultiplicacaoDivisao.size) {
        val op = posMultiplicacaoDivisao[j]
        val valor = BigDecimal(posMultiplicacaoDivisao[j + 1])
        total = when (op) {
            "+" -> total.add(valor, MathContext.DECIMAL64)
            "-" -> total.subtract(valor, MathContext.DECIMAL64)
            else -> throw IllegalArgumentException("Operador inválido")
        }
        j += 2
    }

    return total
}

private fun formatarNumero(valor: BigDecimal): String {
    val arredondado = valor.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
    val normalizado = if (arredondado.compareTo(BigDecimal.ZERO) == 0) {
        BigDecimal.ZERO
    } else {
        arredondado
    }
    val texto = normalizado.toPlainString()
    return if (abs(texto.length) > 18) {
        normalizado.toString()
    } else {
        texto
    }
}
