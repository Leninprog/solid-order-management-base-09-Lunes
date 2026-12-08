
# Order Management System – Aplicación de SOLID

## 1. Información del equipo

- Grupo:
- Integrantes:
  - David Carvajal
  - Lenin Arevalo
  - Giovanny Padilla

## 2. Objetivo

Mejorar el diseño del proyecto Order Management System mediante
la aplicación de los cinco principios SOLID, conservando su
comportamiento funcional.

## 3. Aplicación de los principios SOLID

| Principio | Violación identificada | Solución implementada | Beneficio obtenido |
|-----------|------------------------|-----------------------|--------------------|
| SRP       | OrderService generaba el formato de la factura y construía/enviaba la confirmación del pedido, por lo que tenía razones de cambio de facturación y notificación. | La generación del formato se delegó a InvoiceGenerator y la construcción/envío de confirmaciones a OrderConfirmationNotifier; OrderService conserva la coordinación del flujo. | Los formatos y canales de facturación/notificación pueden cambiar de forma independiente, sin modificar la coordinación de pedidos. |
| OCP       | DiscountCalculator elegía el porcentaje con una cadena if/else por tipo de cliente; cada descuento nuevo obligaba a modificar la lógica de cálculo. | Interfaz DiscountPolicy, implementación PercentageDiscount y registro de políticas en DiscountPolicies; DiscountCalculator solo busca y aplica la política. | Un descuento nuevo se agrega registrando una política, sin tocar el cálculo ni arriesgar los descuentos existentes. |
| LSP       | El contrato de Payment exigía cobrar el total, pero DeferredPayment devolvía 0, y OrderService lo trataba aparte con instanceof. | Se redefinió el contrato (devolver lo cobrado ahora, entre 0 y el monto), válido para ambas modalidades, y se eliminó el instanceof. | Cualquier Payment que cumpla el contrato puede sustituir a otro sin cambiar OrderService. |
| ISP       | NotificationService obligaba a implementar correo, SMS y push; EmailNotification lanzaba UnsupportedOperationException en dos de ellos. | Se reemplazó por la interfaz EmailSender, con la única capacidad que el consumidor (OrderConfirmationNotifier) necesita. | No existen métodos sin soporte; un canal futuro tendrá su propia interfaz sin afectar al correo. |
| DIP       | OrderService dependía de la clase concreta MemoryOrderRepository y creaba sus propias dependencias. | Interfaz OrderRepository inyectada por constructor; las implementaciones se eligen en Main. ListOrderRepository demuestra la sustitución. | El almacenamiento se puede cambiar sin modificar el procesamiento de pedidos, y las pruebas pueden inyectar dobles. |

## 4. Verificación funcional

| Comprobación | Resultado (PASS / FAIL) |
|--------------|-------------------------|
| Compilación y ejecución | PASS |
| Ocho pruebas de regresión originales | PASS |
| Descuento VIP del 20 % | PASS |
| Pago inmediato y diferido | PASS |
| Generación de facturas y notificaciones | PASS |
| Funcionamiento con un repositorio alternativo | PASS |

## 5. Conclusión grupal

La mejora más significativa fue invertir las dependencias de OrderService
y separar sus responsabilidades. Antes creaba y conocía las clases concretas;
ahora solo coordina el flujo y recibe sus colaboradores desde Main. Gracias a
esto se puede cambiar el repositorio, agregar descuentos o probar las
notificaciones sin modificar el procesamiento de pedidos, y las ocho pruebas
originales confirman que el comportamiento se conservó.

## 6. Instrucciones de ejecución

Consultar el archivo GUIA_EJECUCION.md.

Si la refactorización requiere cambios en los comandos de
compilación o ejecución, actualizar dicho archivo.
