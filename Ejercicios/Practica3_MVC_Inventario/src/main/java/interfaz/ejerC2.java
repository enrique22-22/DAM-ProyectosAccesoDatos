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

public class ejerC2 {

	public static void main(String[] args) {
		// 1. Declaramos la conexión fuera del try para poder cerrarla en el bloque finally
		ConexionJdbc conJdbc = null;

		try {
			// 2. Abrimos la conexión con MySQL leyendo el fichero de configuración
			conJdbc = new ConexionJdbc("configuracion/PropiedadesInventario");
			conJdbc.conectar();

			Scanner tec = new Scanner(System.in);

			// 3. Pedimos los datos que identifican el préstamo exacto en la tabla 'salida'
			//    (como actualiza_fecha busca por usuario + articulo + fechasalida, pide los 3)
			System.out.println("Datos de la salida a modificar");
			System.out.println("Id del usuario existente: ");
			Integer idusu = tec.nextInt();

			System.out.println("Id del articulo existente: ");
			Integer idart = tec.nextInt();
			tec.nextLine(); // Consumimos el salto de línea (Enter) pendiente tras nextInt()

			// 4. Pedimos ambas fechas como String respetando los segundos (yyyy-MM-dd HH:mm:ss)
			System.out.println("Fecha de salida existente (yyyy-MM-dd HH:mm:ss): ");
			String fechasalida = tec.nextLine();

			System.out.println("Nueva fecha de devolución (yyyy-MM-dd HH:mm:ss): ");
			String fechadevolucion = tec.nextLine();

			// 5. Definimos la plantilla exacta para convertir texto a fecha/hora (LocalDateTime)
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			LocalDateTime fsalida, fdevolucion;

			// 6. Try-catch anidado: si el usuario escribe mal la fecha, avisamos y salimos con return
			try {
				fsalida = LocalDateTime.parse(fechasalida.trim(), formatter);
				fdevolucion = LocalDateTime.parse(fechadevolucion.trim(), formatter);
			} catch (DateTimeParseException e) {
				System.out.println("Formato de fecha incorrecto. Use yyyy-MM-dd HH:mm:ss");
				return; // Corta el main aquí, pero Java SÍ ejecutará el bloque finally de abajo
			}

			// (Variable de apoyo que la profesora dejó declarada aunque no la llega a usar abajo)
			LocalDateTime ahora = LocalDateTime.now();

			// 7. Instanciamos los 3 DAOs necesarios para consultar y actualizar
			DaoSalida ds = new DaoSalida();
			DaoUsuario dusu = new DaoUsuario();
			DaoArticulo dart = new DaoArticulo();

			// 8. Comprobamos en MySQL que el usuario y el artículo existen realmente
			Usuario usr = dusu.buscarPorId(idusu);
			Articulo art = dart.buscarPorId(idart);

			// 9. Cadena de validaciones de negocio antes de tocar la base de datos:
			if (usr == null || art == null) {
				// Filtro 1: alguno de los dos IDs no existe en su tabla
				System.out.println("El usuario o el artículo no existe");

			} else if (fsalida.isAfter(fdevolucion)) {
				// Filtro 2: la salida es posterior a la devolución (es decir, devolución anterior a salida)
				System.out.println("La fecha de salida no puede ser posterior a la de devolución");

			} else if (fdevolucion.isAfter(fsalida.plusDays(30))) {
				// Filtro 3: han pasado más de 30 días exactos desde la fecha de salida
				System.out.println("La devolución no puede ser más de 30 días posterior a la salida");

			} else {
				// 10. Si supera todas las reglas, empaquetamos los datos en el POJO Salida
				//     (idSalida va a null porque actualiza_fecha lo busca por usuario + artículo + fechasalida)
				Salida salida = new Salida(null, idusu, idart, fsalida, fdevolucion);

				// 11. Ejecutamos el UPDATE en MySQL a través de DaoSalida
				ds.actualiza_fecha(salida);
				System.out.println("Salida actualizada correctamente");
			}

		} catch (BusinessException e) {
			// 12. Capturamos errores lanzados por los DAOs (ej: si esa salida no existe en MySQL)
			System.out.println(e.getMessage());
		} finally {
			// 13. Cerramos siempre la conexión con MySQL si llegó a abrirse
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}
}
