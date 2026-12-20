package interfaz;

import java.util.List;
import java.util.Scanner;

import dao.DaoCita;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class interfaz_ejercicio4 {

	public static void main(String[] args) {

		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);

		try {
			System.out.print("Introduce la especie [PERRO/GATO/AVE/REPTIL/ROEDOR] (Enter = todas): ");
			String especie = sc.nextLine().trim();

			System.out.print("Introduce el precio máximo (Enter = sin límite): ");
			String precioTexto = sc.nextLine().trim();

			// Si pulsan Enter se queda en null para que el DAO ignore este filtro
			Integer precioMax = null;
			if (!precioTexto.isEmpty()) {
				precioMax = Integer.valueOf(precioTexto);
			}

			System.out.print("Introduce el DNI del dueño o parte de él (Enter = todos): ");
			String dniDuenyo = sc.nextLine().trim();

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesVeterinaria");
			conJdbc.conectar();

			List<String> lista = new DaoCita().ejer4Veterinaria(especie, precioMax, dniDuenyo);

			if (lista.isEmpty()) {
				System.out.println("No hay citas que coincidan con esos filtros.");
			} else {
				for (String linea : lista) {
					System.out.println(linea);
				}
			}

		} catch (NumberFormatException e) {
			System.out.println("Error: El precio máximo debe ser un número entero.");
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