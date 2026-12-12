# Trazabilidad del contrato USE ↔ Java

Las invariantes del modelo llevan identificadores estables (`INV_*`). La columna Java señala dónde se aplica la regla en ejecución; las pruebas con esos mismos identificadores cubren los casos principales. Los escenarios SOIL usan las mismas asociaciones y representaciones que el modelo.

| Identificador | Regla | Java | Prueba/escenario |
|---|---|---|---|
| `Fecha.isValid()` | Fecha gregoriana válida | `Fechas.parsear` usa resolución estricta; `java.util.Date` representa una fecha válida | Ambos SOIL crean objetos `Fecha`, asignan sus componentes y los enlazan a su propietario |
| `INV_CIT_02` | Fecha/hora válida | `Cita` exige fecha no nula y año positivo; `LocalDateTime` impide fechas/horas imposibles | Ambos SOIL crean objetos `FechaHora` con componentes y los enlazan mediante `CitaFechaHora` |
| `INV_PER_01` | DNI de ocho dígitos y letra mayúscula | `ReglasDominio.validarDni`, llamado por `Persona` | `ContratoInvariantesTest.INV_PER_01...` |
| `INV_PER_02` | Teléfono numérico positivo | `ReglasDominio.validarTelefono`, llamado por `Persona` | `ContratoInvariantesTest.INV_PER_01...` |
| `INV_EMP_01` | Identificadores de empleados únicos | `GestorEmpleados.anadirEmpleado` | Regla ejercitada por la aplicación mediante el gestor |
| `INV_EMP_02` | Alta posterior al nacimiento | `ReglasDominio.validarFechaAlta`, llamado por `Empleado` | Datos de personal de ambos SOIL |
| `INV_EMP_03` | Fecha de alta civil válida | `ReglasDominio.validarFechaCivil` | Datos de personal de ambos SOIL |
| `INV_EMP_04` | Citas de tratamiento del empleado sin solapamiento | `Empleado.estaDisponible` / `asignarCita` | `CitaFactory` asigna únicamente empleados disponibles |
| `INV_DOC_01` | Citas de diagnóstico y tratamiento del doctor sin solapamiento | `Empleado.estaDisponible` / `Doctor.registrarCitaDiagnostico` | Asignación por `CitaFactory` |
| `INV_CIT_01` | Duración positiva | `Cita`, `CitaFactory.validarDuracion`, `ReglasDominio` | `ContratoInvariantesTest.INV_CIT_03...` |
| `INV_CIT_03` | Un paciente no tiene citas programadas solapadas | `Paciente.validarCita`, `siguienteHuecoDisponible`, `Cita.reprogramar` | `ContratoInvariantesTest.INV_CIT_03...` |
| `INV_CIT_04` | Una sala no tiene citas programadas solapadas | `Sala.agregarCitaACola`, `calcularHueco` | `CitaFactory` y gestión de sala |
| `INV_SAL_01` | Planta positiva | `Sala.Sala` | Datos de salas de ambos SOIL |
| `INV_PAT_01` | Patología con especialidad definida | `Patologia` constructor | Datos de patologías de ambos SOIL |
| `INV_DIA_01` | Inicio diagnóstico no anterior a cita; fin no anterior al inicio | `Diagnostico` constructor y `cerrar` | Diagnósticos de ambos SOIL |
| `INV_DIA_02` | Estado superado si y solo si existe fecha fin | `Diagnostico.validarEstadoYFechaFin`, `cerrar` | `escenario.soil` (diagnóstico superado) |
| `INV_DIA_03` | Cita con diagnóstico debe estar realizada | `CitaDiagnostico.registrarDiagnostico` la marca realizada | Ambos SOIL |
| `INV_CDI_01` | El doctor no es su propio paciente | Constructor y `setDoctor` de `CitaDiagnostico`; `Cita.setPaciente` | Restricción de asignación |
| `INV_CTR_01` | Equipo de tratamiento completo | `CitaFactory.seleccionarEquipo` | `escenario.soil` asigna un profesional por cita |
| `INV_CTR_02` | El equipo solo contiene doctores/enfermeros | `CitaTratamiento.asignarEmpleado` | `CitaFactory` |
| `INV_CTR_03` | Un empleado no es su propio paciente | `CitaTratamiento.asignarEmpleado`, `Cita.setPaciente` | Restricción de asignación |
| `INV_CTR_04` | Cita dentro del periodo del tratamiento | `Tratamiento.anadirCita`, `setFechas` | `EscenarioInvariantesNoCumplidos.soil` lo incumple intencionadamente |
| `INV_CTR_05` | Equipo compatible con la especialidad de la patología | `CitaFactory.seleccionarEquipo`, `CitaTratamiento.asignarEmpleado` | Equipo de tratamiento del escenario válido |
| `INV_TRA_01` | Inicio anterior al fin del tratamiento | `ReglasDominio.validarFechasTratamiento`, `Tratamiento.setFechas` | `ContratoInvariantesTest.INV_TRA_01...` |
| `INV_HIS_01` / `INV_HIS_02` | Patologías activas/pasadas derivadas del historial | `HistorialClinico.getPatologiasActivas` / `getPatologiasPasadas` | El SOIL válido las satisface; el escenario inválido deja conjuntos vacíos |
| `INV_HIS_03` | Sin patología activa duplicada | `HistorialClinico.añadorDiagnosticoAHistorial` | Registro de diagnóstico |
| `INV_HIS_04` | Número de historial único | `HistorialClinico.generarNumero` | Generación del historial |
| `INV_HIS_05` | Apertura entre nacimiento y primer diagnóstico | `HistorialClinico.añadorDiagnosticoAHistorial` | Fechas del escenario válido |

## Correspondencia de representaciones

- Para funcionar con USE 7.0, `Fecha` y `FechaHora` son clases UML ordinarias, no declaraciones `dataType`. `Fecha` tiene los atributos `dia`, `mes`, `anio`; `FechaHora` tiene `anio`, `mes`, `dia`, `hora`, `minuto`, `segundo`, `nano`.
- Las composiciones enlazan cada valor temporal con su propietario: `PersonaFechaNacimiento`, `EmpleadoFechaAlta`, `CitaFechaHora`, `HistorialFechaApertura`, `DiagnosticoFechaInicio`, `DiagnosticoFechaFin`, `TratamientoFechaInicio` y `TratamientoFechaFin`. Los finales `fechaFin` son opcionales, igual que en el dominio Java.
- Los escenarios crean cada fecha con `!new Fecha(...)` o `!new FechaHora(...)`, asignan sus componentes y la enlazan con `!insert (...) into <Asociacion>`. Java mantiene sus representaciones originales: `Fecha` corresponde a las fechas civiles de `java.util.Date`, analizadas/formadas como `dd/MM/yyyy` mediante `Fechas`; `FechaHora` corresponde a `java.time.LocalDateTime`.
- `Fecha.diasAbsolutos()` permite comparar fechas; `FechaHora.segundosAbsolutos()` y `empiezaAntesDeFin()` expresan los mismos solapamientos por intervalos que Java calcula con precisión de nanosegundos.
- `telefono` es `String` en ambos lados; Java y USE requieren que represente un entero positivo.
- `enfermedadesActivas` y `enfermedadesPasadas` son valores derivados en Java mediante getters; en USE se definen mediante invariantes sobre los diagnósticos del historial.
- `CitaDiagnostico.urgencia`, `CitaTratamiento.numeroPersonalNecesario`, `Patologia.especialidad` y las asociaciones de diagnóstico/tratamiento reflejan campos o relaciones Java que faltaban en el modelo anterior.
