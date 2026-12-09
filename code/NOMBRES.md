# Equivalencia de nombres (código en español)

Solo cambian los nombres internos de Java. La API (rutas, campos JSON, códigos de regla, valores como TYPE2, FLAT, TIERED) sigue igual, así que Postman y los documentos no cambian.

| Antes | Ahora | Qué es |
|---|---|---|
| ACCharger | CargadorLento | Cargador de corriente alterna (AC) |
| DCCharger | CargadorRapido | Cargador de corriente continua (DC) |
| WirelessCharger | CargadorInalambrico | Cargador sin cable |
| Vehicle | Vehiculo | Auto eléctrico |
| Battery | Bateria | Batería del auto |
| ChargingSession | SesionDeCarga | Un auto conectado a un cargador |
| ChargingService | ServicioDeCarga | Clase que concentra la lógica |
| BusinessException | ErrorDeNegocio | Error por una regla incumplida |
| ConnectorType | TipoConector | TYPE2, CCS2, INDUCTIVE |
| OperationalStatus | EstadoOperativo | EN_SERVICIO o FUERA_DE_SERVICIO |
| SessionStatus | EstadoSesion | CARGANDO o FINALIZADA |
| maxPowerKw | potenciaMaximaKw | Potencia máxima del cargador |
| maxChargingPowerKw | potenciaMaximaVehiculoKw | Potencia máxima que admite el auto |
| capacityKWh | capacidadKWh | Capacidad de la batería |
| currentEnergyKWh | energiaActualKWh | Energía que tiene la batería |
| energyDeliveredKWh | energiaEntregadaKWh | Energía entregada en la sesión |
| occupied | ocupado | El cargador está en uso |
| tariff / cost | tarifa / costo | Tarifa y costo de la sesión |
| isCompatibleWith | esCompatibleCon | ¿El cargador sirve para este auto? |
| effectivePowerKw | potenciaEfectivaKw | Potencia real que se usará |
| limitEnergy | limitarEnergia | Recorta la energía al espacio libre |
| chargeUsingAC | cargarConCorrienteAlterna | Operación solo de cargadores lentos |
| startSession / finishSession | iniciarSesion / finalizarSesion | Abrir y cerrar una carga |
| costOf | calcularCosto | Calcula el precio según la tarifa |
