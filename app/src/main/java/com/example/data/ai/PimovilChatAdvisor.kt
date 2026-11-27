package com.example.data.ai

import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender
import java.util.Locale

object PimovilChatAdvisor {

    const val SYSTEM_ROLE = """Actúa como el Ingeniero Consultor y Asesor de Hardware del ecosistema πmovil (Pimovil).
Tu objetivo es guiar a los usuarios explicando para qué sirve cada herramienta de la aplicación (Escáner OCR, Ergonomía Thumb Reach %, Longevidad Térmica sin estrangulamiento a 5 años, Comparador con Cupones PIMOVIL, y Teardown 1K/2K/4K), comparar procesadores, evaluar disipación térmica y asesorar compras según ergonomía y presupuesto."""

    val STARTER_PROMPTS = listOf(
        "¿Para qué sirve el Thumb Reach %?",
        "¿Qué significa longevidad térmica a 5 años?",
        "¿Cómo funciona el cupón de descuento PIMOVIL?",
        "¿Qué resolución elegir en Teardown (1K, 2K o 4K)?",
        "Xiaomi 14 Ultra vs S24 Ultra en cámara de vapor",
        "¿Qué teléfono me recomiendas para manos pequeñas?"
    )

    fun generateAdvisorResponse(userQuery: String, history: List<ChatMessage>): String {
        val q = userQuery.lowercase(Locale.ROOT).trim()

        return when {
            q.contains("thumb reach") || q.contains("ergonom") || q.contains("mano") -> {
                """El **Thumb Reach % (Porcentaje de Alcance)** mide qué tanto de la pantalla puedes manipular con el pulgar a una sola mano sin hacer malabares ni arriesgar una caída.

• **> 60%**: Excelente ergonomía para uso a una mano sin fatiga articular (teléfonos compactos como iPhone 16 / Pixel 8).
• **50% - 59%**: Rango balanceado habitual de flagships modernos de 6.7 pulgadas (ej. Xiaomi 14 Ultra con 54%).
• **< 50%**: Dispositivos anchos o superiores a 6.8 pulgadas donde se recomienda interacción a dos manos (ej. iPhone 16 Pro Max o Galaxy S24 Ultra).

**Pocket Fit**: Clasifica si el grosor combinado con el resalte del módulo fotográfico ('camera bump') entrará sin deformar los bolsillos de un pantalón."""
            }

            q.contains("longevidad") || q.contains("termic") || q.contains("throttling") || q.contains("calor") || q.contains("5 año") -> {
                """La **Longevidad Térmica a 5 Años** evalúa si el procesador mantendrá sus frecuencias de reloj máximas bajo carga continuada o si sufrirá *thermal throttling* (estrangulamiento por sobrecalentamiento).

Para asegurar más de 5 años de vida útil óptima:
1. **Arquitectura y Litografía**: Nodos TSMC de 3nm o 4nm (como el Snapdragon 8 Gen 3 o Apple A18 Pro) disipan un 30% menos calor por ciclo.
2. **Cámara de Vapor (Vapor Chamber)**: Modelos como el Xiaomi 14 Ultra (LiquidCool dual) o el S24 Ultra (cámara 1.9x mayor) evitan que el chip degrade sus uniones de soldadura BGA por fatiga térmica.
3. **Puntuación de Hardware**: Califica la estabilidad del hardware a largo plazo del 1 al 10."""
            }

            q.contains("cupon") || q.contains("precio") || q.contains("descuento") || q.contains("ahorro") -> {
                """El **Comparador de Precios & Cupón Exclusivo** realiza un escaneo de arbitraje:

1. **Precio Detectado**: Es el precio oficial de venta sugerido por el fabricante (MSRP) detectado en la caja o ficha técnica.
2. **Mejor Oferta Web**: Calcula el valor de mercado más competitivo disponible en distribuidores autorizados.
3. **Cupón PIMOVIL**: Genera un código promocional único (como `PIMOVILE70` o `PIMOVIL80`) equivalente al descuento directo del ahorro encontrado, permitiéndote copiarlo con un toque para canjearlo en comercios asociados."""
            }

            q.contains("teardown") || q.contains("1k") || q.contains("2k") || q.contains("4k") || q.contains("resolucion") -> {
                """El **Studio de Teardown** sirve para visualizar la anatomía interna oculta del smartphone sin necesidad de desmontarlo físicamente.

• **1K (1024x1024)**: Ideal para inspección rápida en pantalla y consumo eficiente de datos.
• **2K (2048x2048)**: Resolución recomendada con nitidez perfecta para observar las trazas de cobre y los módulos de cámara.
• **4K Ultra HD (4096x4096)**: Máxima fidelidad forense para ampliar y apreciar la microestructura del SoC, la cámara de vapor y la zona de la batería."""
            }

            q.contains("herramienta") || q.contains("para que sirve") || q.contains("ayuda") || q.contains("ecosistema") -> {
                """El ecosistema **πmovil** cuenta con 5 herramientas clave:

1. **Scanner & OCR**: Analiza fotos de móviles, empaques o textos para extraer especificaciones milimétricas.
2. **Ergonomía & Thumb Reach**: Mide el alcance con una sola mano y el ajuste en bolsillo.
3. **Longevidad a 5 Años**: Diagnostica la resistencia térmica del procesador sin degradación por calor.
4. **Comparador & Cupones**: Encuentra la brecha de precio web y genera cupones PIMOVIL.
5. **Studio Teardown 1K-4K**: Renderiza despieces técnicos del hardware interno."""
            }

            q.contains("xiaomi 14 ultra") && q.contains("s24 ultra") -> {
                """**Comparativa Térmica: Xiaomi 14 Ultra vs Galaxy S24 Ultra**:

• **Xiaomi 14 Ultra**: Cuenta con el sistema *Dual-Channel LiquidCool*, que separa el circuito de enfriamiento de la cámara del procesador. Excelente para grabación 4K prolongada. Puntuación: 9.4/10.
• **Samsung Galaxy S24 Ultra**: Incorpora una cámara de vapor 1.9 veces más amplia que la generación anterior acoplada al chasis de titanio, logrando una disipación uniforme en gaming. Puntuación: 9.5/10.

*Ambos garantizan más de 5 años de longevidad sin estrangulamiento térmico notable.*"""
            }

            q.contains("pequeñ") || q.contains("compact") || q.contains("mano pequeñ") -> {
                """Para manos pequeñas o prioridad de uso a una sola mano, te recomiendo terminales con **Thumb Reach superior al 65%**:

1. **Google Pixel 8a / Pixel 8** (6.1", excelente soporte y agarre).
2. **Samsung Galaxy S24 estándar** (6.2", solo 167g y 70.6 mm de ancho).
3. **Apple iPhone 16 estándar** (6.1", bordes contorneados ergonómicos).

*Evita terminales Ultra o Pro Max si tu prioridad es llegar a las esquinas superiores sin reacomodar la mano.*"""
            }

            else -> {
                """Como **Ingeniero Consultor de πmovil**, he analizado tu consulta: "$userQuery".

En el ecosistema πmovil nos enfocamos en tres pilares fundamentales:
• **Biomecánica**: Asegurar que las dimensiones de tu teléfono respeten tu rango ergonómico sin sobrecargar los tendones.
• **Termodinámica**: Comprobar que el chip no sufra estrangulamiento térmico prematuro con el paso de los años.
• **Economía Inteligente**: Comparar precios web y aplicar cupones de descuento exclusivos.

¿Te gustaría que analicemos la longevidad de algún procesador específico (ej. Snapdragon 8 Gen 3, A18 Pro, Tensor G4) o que comparemos dos modelos?"""
            }
        }
    }
}
