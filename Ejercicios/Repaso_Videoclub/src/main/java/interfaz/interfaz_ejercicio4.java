package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoPelicula;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class interfaz_ejercicio4 {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);
		
		try {
			System.out.print("Introduce el login del socio (Enter = todos): ");
			String userLog = sc.nextLine().trim();

			System.out.print("Introduce el tipo de operación [RESERVA/ALQUILER] (Enter = todos): ");
			String tipoOperacion = sc.nextLine().trim();
			
			if (!tipoOperacion.isEmpty()
			        && !tipoOperacion.equalsIgnoreCase("ALQUILER")
			        && !tipoOperacion.equalsIgnoreCase("RESERVA")) {
			    System.out.println("Error: Tipo de operación no válido. Usa ALQUILER o RESERVA.");
			    return;
			}

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesVideoclub");
			conJdbc.conectar();

			List<String> lista = new DaoPelicula().ejer4(userLog, tipoOperacion);

			if (lista.isEmpty()) {
				System.out.println("No hay películas que coincidan con esos filtros.");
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
