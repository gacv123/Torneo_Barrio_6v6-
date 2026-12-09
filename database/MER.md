# Modelo Entidad-Relación (MER) - Torneo Barrio 6v6

## Diagrama Entidad-Relación

```mermaid
erDiagram
    DELEGADO ||--o{ INSCRIPCION_EQUIPO : "gestiona (1:N)"

    DELEGADO {
        varchar(12) rut PK
        varchar(80) nombre_completo
        varchar(9) telefono
    }

    INSCRIPCION_EQUIPO {
        varchar(6) codigo PK
        varchar(15) tipo_equipo
        varchar(60) nombre_equipo
        int cantidad_jugadores
        int partidos_jugados
        int diferencia_gol
        varchar(20) estado
        varchar(60) barrio_origen "Nullable (Equipo Nuevo)"
        varchar(30) nivel_inicial "Nullable (Equipo Nuevo)"
        int torneos_previos "Nullable (Equipo Histórico)"
        varchar(30) mejor_puesto "Nullable (Equipo Histórico)"
        varchar(12) rut_delegado FK
    }
```

## Justificación de Normalización (3FN)
* **Primera Forma Normal (1FN):** Todos los atributos son atómicos y cada tabla cuenta con su llave primaria única (`rut` y `codigo`).
* **Segunda Forma Normal (2FN):** No existen dependencias parciales; todos los atributos no clave dependen completamente de su respectiva llave primaria.
* **Tercera Forma Normal (3FN):** Los datos del delegado (`nombre_completo`, `telefono`) se separaron en su propia tabla `DELEGADO` para evitar redundancia y dependencias transitivas dentro de `INSCRIPCION_EQUIPO`, vinculándose mediante la llave foránea `rut_delegado` (relación `1:N`).
