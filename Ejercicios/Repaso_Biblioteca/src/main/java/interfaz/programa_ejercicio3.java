package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoLibro;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class programa_ejercicio3 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);
		
		try {
			System.out.print("Introduce el login del usuario (Enter = todos): ");
			String userLog = sc.nextLine().trim();

			System.out.print("Introduce el tipo de operación [RESERVA/PRESTAMO/DEPOSITO] (Enter = todos): ");
			String tipoOperacion = sc.nextLine().trim();

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesBiblioteca");
			conJdbc.conectar();

			List<String> lista = new DaoLibro().ejer3(userLog, tipoOperacion);

			if (lista.isEmpty()) {
				System.out.println("No hay usuarios que coincidan con esos filtros.");
			} else {
				for (String linea : lista) {
					System.out.println(linea);
				}
			}

		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}

}
