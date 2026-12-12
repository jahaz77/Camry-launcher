package com.camry.launcher

/**
 * Qué significa cada código de falla, en español y sin internet. Trae los más comunes (genéricos y los que
 * más salen en Toyota 2AZ-FE); para los demás da al menos el sistema al que pertenece.
 */
object Dtc {
    private val known = mapOf(
        // aire / combustible
        "P0100" to "Sensor de flujo de aire (MAF): falla del circuito",
        "P0101" to "Sensor de flujo de aire (MAF): lectura fuera de rango (sucio o fuga de aire)",
        "P0102" to "Sensor de flujo de aire (MAF): señal baja",
        "P0103" to "Sensor de flujo de aire (MAF): señal alta",
        "P0110" to "Sensor de temperatura del aire de admisión: falla",
        "P0112" to "Sensor de temperatura del aire de admisión: señal baja",
        "P0113" to "Sensor de temperatura del aire de admisión: señal alta (conector suelto)",
        "P0115" to "Sensor de temperatura del motor: falla del circuito",
        "P0116" to "Sensor de temperatura del motor: lectura fuera de rango",
        "P0117" to "Sensor de temperatura del motor: señal baja",
        "P0118" to "Sensor de temperatura del motor: señal alta",
        "P0120" to "Sensor de posición del acelerador: falla",
        "P0121" to "Sensor de posición del acelerador: lectura fuera de rango",
        "P0122" to "Sensor de posición del acelerador: señal baja",
        "P0123" to "Sensor de posición del acelerador: señal alta",
        "P0125" to "El motor tarda en calentar lo suficiente",
        "P0128" to "Termostato: el motor no alcanza la temperatura normal (termostato abierto)",
        "P0130" to "Sensor de oxígeno 1 (antes del catalizador): falla",
        "P0133" to "Sensor de oxígeno 1: respuesta lenta (desgastado)",
        "P0134" to "Sensor de oxígeno 1: sin actividad",
        "P0135" to "Sensor de oxígeno 1: falla del calentador",
        "P0136" to "Sensor de oxígeno 2 (después del catalizador): falla",
        "P0137" to "Sensor de oxígeno 2: voltaje bajo",
        "P0138" to "Sensor de oxígeno 2: voltaje alto",
        "P0139" to "Sensor de oxígeno 2: respuesta lenta",
        "P0141" to "Sensor de oxígeno 2: falla del calentador",
        "P0171" to "Mezcla pobre (entra aire de más o falta gasolina): fuga de vacío, MAF sucio o bomba débil",
        "P0172" to "Mezcla rica (sobra gasolina): inyector goteando, MAF o sensor de oxígeno",
        "P0174" to "Mezcla pobre (banco 2)",
        "P0175" to "Mezcla rica (banco 2)",
        "P0201" to "Inyector del cilindro 1: falla del circuito",
        "P0202" to "Inyector del cilindro 2: falla del circuito",
        "P0203" to "Inyector del cilindro 3: falla del circuito",
        "P0204" to "Inyector del cilindro 4: falla del circuito",
        "P0220" to "Sensor 2 del acelerador: falla",
        "P0230" to "Bomba de gasolina: falla del circuito",
        // encendido
        "P0300" to "Fallas de encendido en varios cilindros (bujías, bobinas, inyectores o mezcla)",
        "P0301" to "Falla de encendido en el cilindro 1 (bujía o bobina)",
        "P0302" to "Falla de encendido en el cilindro 2 (bujía o bobina)",
        "P0303" to "Falla de encendido en el cilindro 3 (bujía o bobina)",
        "P0304" to "Falla de encendido en el cilindro 4 (bujía o bobina)",
        "P0325" to "Sensor de detonación (cascabeleo): falla",
        "P0327" to "Sensor de detonación: señal baja",
        "P0328" to "Sensor de detonación: señal alta",
        "P0335" to "Sensor de posición del cigüeñal: falla (puede apagarse o no arrancar)",
        "P0340" to "Sensor de posición del árbol de levas: falla",
        "P0351" to "Bobina del cilindro 1: falla del circuito",
        "P0352" to "Bobina del cilindro 2: falla del circuito",
        "P0353" to "Bobina del cilindro 3: falla del circuito",
        "P0354" to "Bobina del cilindro 4: falla del circuito",
        // VVT (tiempo variable)
        "P0010" to "Válvula del tiempo variable (VVT): falla del circuito",
        "P0011" to "Tiempo variable (VVT) adelantado de más: aceite bajo/sucio o válvula VVT",
        "P0012" to "Tiempo variable (VVT) atrasado de más: aceite bajo/sucio o válvula VVT",
        "P0016" to "Cigüeñal y árbol de levas desfasados (cadena estirada o VVT)",
        // emisiones
        "P0400" to "Recirculación de gases (EGR): falla",
        "P0420" to "Catalizador con baja eficiencia (catalizador gastado o sensor de oxígeno)",
        "P0430" to "Catalizador con baja eficiencia (banco 2)",
        "P0440" to "Sistema de vapores de gasolina (EVAP): falla",
        "P0441" to "Sistema EVAP: flujo de purga incorrecto (válvula de purga)",
        "P0442" to "Sistema EVAP: fuga pequeña (revisa el tapón de gasolina)",
        "P0446" to "Sistema EVAP: falla de la válvula de ventilación",
        "P0451" to "Sistema EVAP: sensor de presión fuera de rango",
        "P0455" to "Sistema EVAP: fuga grande (tapón de gasolina flojo o mal cerrado)",
        "P0456" to "Sistema EVAP: fuga muy pequeña (tapón de gasolina o mangueras)",
        // velocidad / ralentí / eléctrico
        "P0500" to "Sensor de velocidad del vehículo: falla",
        "P0505" to "Control del ralentí: falla (cuerpo de aceleración sucio)",
        "P0506" to "Ralentí más bajo de lo esperado",
        "P0507" to "Ralentí más alto de lo esperado (fuga de vacío o cuerpo de aceleración sucio)",
        "P0560" to "Voltaje del sistema fuera de rango (batería o alternador)",
        "P0562" to "Voltaje del sistema bajo (batería o alternador)",
        "P0563" to "Voltaje del sistema alto (regulador del alternador)",
        "P0600" to "Falla de comunicación de la computadora del motor",
        "P0606" to "Falla interna de la computadora del motor",
        "P0630" to "Número de serie (VIN) no programado en la computadora",
        // transmisión automática
        "P0700" to "La transmisión reportó una falla (hay otro código de transmisión)",
        "P0705" to "Sensor de posición de la palanca (P-R-N-D): falla",
        "P0710" to "Sensor de temperatura del aceite de transmisión: falla",
        "P0711" to "Sensor de temperatura del aceite de transmisión: lectura fuera de rango",
        "P0712" to "Sensor de temperatura del aceite de transmisión: señal baja",
        "P0713" to "Sensor de temperatura del aceite de transmisión: señal alta",
        "P0715" to "Sensor de velocidad de entrada de la transmisión: falla",
        "P0717" to "Sensor de velocidad de entrada de la transmisión: sin señal",
        "P0720" to "Sensor de velocidad de salida de la transmisión: falla",
        "P0741" to "Convertidor de par: el embrague de bloqueo no engancha (aceite de transmisión o solenoide)",
        "P0750" to "Solenoide de cambios A: falla",
        "P0755" to "Solenoide de cambios B: falla",
        "P0760" to "Solenoide de cambios C: falla",
        "P0765" to "Solenoide de cambios D: falla",
        "P0770" to "Solenoide de cambios E: falla",
        "P0771" to "Solenoide de cambios E: atorado (aceite de transmisión sucio)",
        "P0773" to "Solenoide de cambios E: falla eléctrica",
        "P2714" to "Solenoide de presión D: atorado (aceite de transmisión sucio)",
        "P2716" to "Solenoide de presión D: falla eléctrica",
        "P2757" to "Control del convertidor de par: falla del circuito",
        "P2759" to "Control del convertidor de par: falla eléctrica",
        // acelerador electrónico y otros
        "P2102" to "Motor del acelerador electrónico: señal baja",
        "P2103" to "Motor del acelerador electrónico: señal alta",
        "P2111" to "Acelerador electrónico atorado abierto",
        "P2112" to "Acelerador electrónico atorado cerrado",
        "P2118" to "Motor del acelerador electrónico: corriente fuera de rango",
        "P2119" to "Cuerpo de aceleración: falla de funcionamiento",
        "P2135" to "Sensores del acelerador no coinciden",
        "P2195" to "Sensor aire/combustible: indica pobre todo el tiempo",
        "P2196" to "Sensor aire/combustible: indica rico todo el tiempo",
        "P2237" to "Sensor aire/combustible: falla del circuito",
        "P2238" to "Sensor aire/combustible: señal baja",
        "P2239" to "Sensor aire/combustible: señal alta",
        "P2240" to "Sensor aire/combustible: falla",
        "P2440" to "Válvula de aire secundario: atorada abierta",
        "P2A00" to "Sensor aire/combustible: respuesta lenta"
    )

    private fun system(code: String): String {
        if (code.length < 5) return "Código"
        if (code[0] == 'P' && (code[1] == '1' || code[1] == '3')) return "Código propio de Toyota (motor/transmisión)"
        return when (code[0]) {
            'P' -> when (code[2]) {
                '0', '1', '2' -> "Mezcla de aire y gasolina"
                '3' -> "Encendido / fallas de encendido"
                '4' -> "Control de emisiones"
                '5' -> "Velocidad, ralentí o sistema eléctrico"
                '6' -> "Computadora del motor"
                '7', '8', '9' -> "Transmisión"
                else -> "Motor o transmisión"
            }
            'C' -> "Chasis (frenos ABS, suspensión, dirección)"
            'B' -> "Carrocería (bolsas de aire, aire acondicionado, puertas)"
            'U' -> "Comunicación entre computadoras del carro"
            else -> "Código"
        }
    }

    /** "P0420 — Catalizador con baja eficiencia…" o, si no está en la lista, el sistema al que pertenece. */
    fun describe(code: String): String = known[code.uppercase()] ?: (system(code.uppercase()) + ": revisa con un taller o pregúntale al asistente")

    /** ¿Es seguro seguir manejando? Una pista general (no sustituye al mecánico). */
    fun urgent(code: String): Boolean = code.uppercase().let { c ->
        c in setOf("P0300", "P0301", "P0302", "P0303", "P0304", "P0335", "P0011", "P0012", "P0016", "P0117", "P0118", "P0562", "P2111", "P2112", "P0741")
    }
}
