package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import dao.DaoOperacion;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class interfaz_ejercicio5 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);

		try {
			System.out.print("Introduce el login del socio: ");
			String login = sc.nextLine().trim();
			if (login.isEmpty()) {
				System.out.println("Error: El login del socio es obligatorio.");
				return;
			}

			System.out.print("Introduce el código de la película: ");
			String codigo = sc.nextLine().trim();
			if (codigo.isEmpty()) {
				System.out.println("Error: El código de la película es obligatorio.");
				return;
			}

			System.out.print("Introduce la fecha de devolución (yyyy-MM-dd HH:mm:ss): ");
			String fechaTexto = sc.nextLine().trim();
			if (fechaTexto.isEmpty()) {
				System.out.println("Error: La fecha de devolución es obligatoria.");
				return;
			}

			DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime fechaDevolucion = LocalDateTime.parse(fechaTexto, formato);

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesVideoclub");
			conJdbc.conectar();

			DaoOperacion daoOperacion = new DaoOperacion();
			boolean devuelto = daoOperacion.devolucion(login, codigo, fechaDevolucion);

			if (devuelto) {
				System.out.println("Devolución registrada correctamente.");
			}

		} catch (DateTimeParseException e) {
			System.out.println("Error: Formato de fecha incorrecto (usa yyyy-MM-dd HH:mm:ss).");
		} catch (BusinessException e) {
			System.out.println("Error en la base de datos: " + e.getMessage());
		} finally {
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
			sc.close();
		}
	}

}
