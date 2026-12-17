package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import dao.DaoOperacion;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class programa_ejercicio5 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);

		
		try {
			
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();
			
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

			System.out.print("Fecha de devolucion (yyyy-MM-dd HH:mm:ss): ");
			String fechaDevolucion = sc.nextLine();
			
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime fdevolucion;

			try {
				fdevolucion = LocalDateTime.parse(fechaDevolucion.trim(), formatter);
			} catch (DateTimeParseException e) {
				System.out.println("Formato de fecha incorrecto. Use yyyy-MM-dd HH:mm:ss");
				return;
			}
			
			//DaoOperacion daoOperacion = new DaoOperacion();
			//Integer idOperacion = daoOperacion.devolucion_libro(userLog, isbn, fdevolucion);

			//if (idOperacion != null) {
				//System.out.println("Comprobación correcta. Se puede devolver la operación con ID: " + idOperacion);
			//}
			
			DaoOperacion daoOperacion = new DaoOperacion();
			boolean correcto = daoOperacion.registrarDevolucion(userLog, isbn, fdevolucion);

			if (correcto) {
				System.out.println("Devolución registrada correctamente.");
			}


		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
			sc.close();
		}
	}

}
