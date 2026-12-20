package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import dao.DaoOperacion;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

/* =========================================================================
   SI EL ENUNCIADO DICE: "Registrar una devolución / actualizar / dar de baja
   comprobando una serie de restricciones antes de modificar la base de datos"
   - E (Entradas): identificadores necesarios + dato nuevo (ej. nueva fecha).
   - R (Reglas -> van en el DAO lanzando BusinessException):
       * "préstamo/operación activa o sin devolver" -> buscar con WHERE fechaDevolucion IS NULL.
       * "no puede ser anterior a..." -> fdev.isBefore(finicio).
       * "no puede superar los N días desde..." -> fdev.isAfter(finicio.plusDays(N)).
       * "si es alta de préstamo (c1)" -> comprobar estado 'operativo' y que ni usuario ni artículo tengan otro con fechaDevolucion IS NULL.
       * "si es cambio de estado (b2)" -> impedir operativo/mantenimiento <-> retirado.
   - S (Salida): confirmar si se realizó correctamente (boolean / void / int filas) o mostrar e.getMessage().
   ========================================================================= */
public class programa_ejercicio5 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);

		
		try {
			
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();
			
			// [SI DICE "dado el login / ID obligatorio"]: trim() + comprobar isEmpty() antes de llamar al DAO
			System.out.print("Introduce el login del usuario: ");
			String userLog = sc.nextLine().trim();
			if (userLog.isEmpty()) {
				System.out.println("El login no puede estar vacío.");
				return;
			}

			System.out.print("Introduce el isbn del libro: ");
			String isbn = sc.nextLine().trim();
			if (isbn.isEmpty()) {
				System.out.println("El ISBN no puede estar vacío.");
				return;
			}

			// [SI DICE "la nueva fecha de devolución..."]:
			// - Si en BD es DATETIME -> LocalDateTime + "yyyy-MM-dd HH:mm:ss" (o "dd/MM/yyyy HH:mm")
			// - Si en BD es DATE     -> LocalDate + "yyyy-MM-dd" (o "dd/MM/yyyy")
			// - Si es java.util.Date -> SimpleDateFormat + try/catch (ParseException)
			System.out.print("Fecha de devolucion (yyyy-MM-dd HH:mm:ss): ");
			String fechaDevolucion = sc.nextLine();
			
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime fdevolucion;

			// [SIEMPRE CAPTURAR FORMATO DE FECHA]: avisa limpio si escriben mal la fecha
			try {
				fdevolucion = LocalDateTime.parse(fechaDevolucion.trim(), formatter);
			} catch (DateTimeParseException e) {
				System.out.println("Formato de fecha incorrecto. Use yyyy-MM-dd HH:mm:ss");
				return;
			}
			
			// [PATRÓN EN 2 PASOS (ej. exerc1)]: un método solo comprueba y devuelve ID/boolean; otro ejecuta el cambio
			//DaoOperacion daoOperacion = new DaoOperacion();
			//Integer idOperacion = daoOperacion.devolucion_libro(userLog, isbn, fdevolucion);

			//if (idOperacion != null) {
				//System.out.println("Comprobación correcta. Se puede devolver la operación con ID: " + idOperacion);
			//}
			
			// [PATRÓN TODO EN UNO]: el DAO valida todas las reglas de negocio y hace el UPDATE/INSERT
			DaoOperacion daoOperacion = new DaoOperacion();
			boolean correcto = daoOperacion.registrarDevolucion(userLog, isbn, fdevolucion);

			if (correcto) {
				System.out.println("Devolución registrada correctamente.");
			}


		} catch (BusinessException e) {
			// [AQUÍ CAEN TODOS LOS "throw new BusinessException(...)" DE TUS REGLAS DEL DAO]
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
			sc.close();
		}
	}

}