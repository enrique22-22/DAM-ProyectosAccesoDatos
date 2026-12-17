package interfaz;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import dao.DaoArticulo;
import dao.DaoSalida;
import dao.DaoUsuario;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Articulo;
import pojos.Salida;
import pojos.Usuario;

public class exerc2 {
	public static void main(String[] args) {
		ConexionJdbc conJdbc = null;

		try {
			conJdbc = new ConexionJdbc("configuracion/PropiedadesInventario");
			conJdbc.conectar();

			Scanner tec = new Scanner(System.in);

			// OBTENER VALORES DE ENTRADA
			System.out.println("Datos de la salida a modificar");
			System.out.println("Id del usuario existente: ");
			Integer idusu = tec.nextInt();

			System.out.println("Id del articulo existente: ");
			Integer idart = tec.nextInt();
			tec.nextLine(); // consumir el salto de línea pendiente

			System.out.println("Fecha de salida existente (yyyy-MM-dd HH:mm:ss): ");
			String fechasalida = tec.nextLine();

			System.out.println("Nueva fecha de devolución (yyyy-MM-dd HH:mm:ss): ");
			String fechadevolucion = tec.nextLine();

			// Transformar String -> LocalDateTime
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime fsalida, fdevolucion;
			try {
				fsalida = LocalDateTime.parse(fechasalida.trim(), formatter);
				fdevolucion = LocalDateTime.parse(fechadevolucion.trim(), formatter);
			} catch (DateTimeParseException e) {
				System.out.println("Formato de fecha incorrecto. Use yyyy-MM-dd HH:mm:ss");
				return;
			}
			LocalDateTime ahora = LocalDateTime.now();

			DaoSalida ds = new DaoSalida();
			DaoUsuario dusu = new DaoUsuario();
			DaoArticulo dart = new DaoArticulo();

			// Buscar usuario y artículo
			Usuario usr = dusu.buscarPorId(idusu);
			Articulo art = dart.buscarPorId(idart);

			if (usr == null || art == null) {
				System.out.println("El usuario o el artículo no existe");
			} else if (fsalida.isAfter(fdevolucion)) {
				System.out.println("La fecha de salida no puede ser posterior a la de devolución");
			} else if (fdevolucion.isAfter(fsalida.plusDays(30))) {
				System.out.println("La devolución no puede ser más de 30 días posterior a la salida");
			} else {
				Salida salida = new Salida(null, idusu, idart, fsalida, fdevolucion);
				ds.actualiza_fecha(salida);
				System.out.println("Salida actualizada correctamente");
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