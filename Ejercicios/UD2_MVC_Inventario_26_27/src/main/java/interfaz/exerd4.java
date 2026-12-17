package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import dao.DaoSalida;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

// d4. Usuarios (y su grupo o departamento) que han hecho un prestamo entre dos fechas
public class exerd4 {

	public static void main(String[] args) {
		ConexionJdbc conJdbc = null;
		Scanner tec = new Scanner(System.in);
		try {
			DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

			System.out.print("Desde (yyyy-MM-dd HH:mm:ss): ");
			LocalDateTime desde = LocalDateTime.parse(tec.nextLine().trim(), format);

			System.out.print("Hasta (yyyy-MM-dd HH:mm:ss): ");
			LocalDateTime hasta = LocalDateTime.parse(tec.nextLine().trim(), format);

			if (desde.isAfter(hasta)) {
				System.out.println("La fecha inicial no puede ser posterior a la final");
				return;
			}

			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			List<String> lista = new DaoSalida().buscar_fechas(desde, hasta);
			if (lista.isEmpty()) {
				System.out.println("No hay préstamos entre esas fechas");
			}
			for (String linea : lista) {
				System.out.println(linea);
			}
		} catch (DateTimeParseException e) {
			System.out.println("Formato de fecha incorrecto. Use yyyy-MM-dd HH:mm:ss");
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) conJdbc.desconectar();
		}
	}
}
