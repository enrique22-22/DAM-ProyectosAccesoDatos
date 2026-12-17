package interfaz;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Scanner;

import pojos.Articulo;
import pojos.Salida;
import pojos.Usuario;
import jdbc.ConexionJdbc;
import dao.DaoArticulo;
import dao.DaoSalida;
import dao.DaoUsuario;
import excepciones.BusinessException;

public class exerc1 {
	public static void main(String[] args) {
		ConexionJdbc conJdbc = null;
		Integer idart = null, idusu = null;
		Boolean estado = false;
		LocalDateTime ahora;
		DaoUsuario dusu = new DaoUsuario();
		DaoSalida ds = new DaoSalida();
		DaoArticulo dart = new DaoArticulo();
		Salida salida = null;

		try {
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();
			Scanner tec = new Scanner(System.in);
			// OBTENER VALORES DE ENTRADA
			// El enunciado no especifica el valor de entrada para el usuario y el artículo,
			// para hacer el ejemplo más completo
			// y puesto que los usuarios no suelen conocer los id ponemos otros valores
			System.out.println("Usuario id: ");
			idusu = tec.nextInt();
			tec.nextLine();
			System.out.println("Num id del articulo: ");
			idart = tec.nextInt();
			tec.nextLine();
			ahora = LocalDateTime.now();
			Usuario usr = dusu.buscarPorId(idusu);
			Articulo art = dart.buscarPorId(idart);
			if (usr != null && art != null) {
				salida = new Salida(null, idusu, idart, ahora, null);
				estado = ds.grabar_prestamos(salida);
				if (estado) {
					ds.grabar(salida);
				} else
					System.out.println("El usuario ya tiene artículos o el articulo no se puede prestar");
			} else
				System.out.println("El usuario o el artículo no existe");
		} catch (BusinessException e) {
			e.printStackTrace();
			System.out.println(e.getMessage());
		} finally {
			conJdbc.desconectar();
		}

	}
}
