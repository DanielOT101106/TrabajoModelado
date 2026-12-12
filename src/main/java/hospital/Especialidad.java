package hospital;

/**
 * Especialidad médica. SIN_ESPECIALIDAD indica que no hace falta doctor
 * especializado y que enfermeros pueden tratar. [RF-06]
 * (El enunciado la llama NO_ESPECIALIDAD; se respeta el nombre del diagrama.)
 */
public enum Especialidad { SIN_ESPECIALIDAD, RADIOLOGO, MEDICINA_GENERAL, CARDIOLOGO, TRAUMATOLOGO }
