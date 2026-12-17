package interfaz;

import java.util.Date;
import java.util.Scanner;

import dao.DaoArticulo;
import dao.DaoDepartamento;
import jdbc.ConexionJdbc;
import pojos.Articulo;

public class ejerB1_InsertarArticulo {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Scanner sc = new Scanner(System.in);

		try {
			// 1. Conectamos primero con MySQL porque antes de insertar tendremos que consultar
			//    el ID del departamento por su nombre
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			// 2. Pedimos por teclado todos los campos obligatorios del enunciado
			System.out.print("ID del nuevo artículo: ");
			Integer idArticulo = sc.nextInt();
			sc.nextLine(); // Limpiamos el Enter que deja nextInt() antes de leer texto

			System.out.print("Número de serie: ");
			String numSerie = sc.nextLine();

			System.out.print("ID del usuario que da el alta: ");
			Integer idUsuario = sc.nextInt();

			System.out.print("ID del modelo: ");
			Integer idModelo = sc.nextInt();

			System.out.print("ID del espacio: ");
			Integer idEspacio = sc.nextInt();
			sc.nextLine(); // Limpiamos el Enter antes de leer el nombre del departamento

			System.out.print("Nombre del departamento: ");
			String nombreDept = sc.nextLine();

			// 3. Traducimos el nombre del departamento a su ID usando DaoDepartamento
			DaoDepartamento daoDep = new DaoDepartamento();
			Integer idDepartamento = daoDep.buscarNombre(nombreDept);

			// 4. Comprobamos si el departamento existe antes de intentar grabar el artículo
			if (idDepartamento == null) {
				System.out.println("Error: No existe ningún departamento llamado '" + nombreDept + "'");
			} else {
				// 5. Creamos el objeto Articulo y le cargamos todos los datos
				Articulo art = new Articulo();
				art.setIdArticulo(idArticulo);
				art.setNumserie(numSerie);
				art.setFechaalta(new Date()); // new Date() coge la fecha actual del sistema
				art.setUsuarioalta(idUsuario);
				art.setModelo(idModelo);
				art.setDepartamento(idDepartamento);
				art.setEspacio(idEspacio);

				// 6. Llamamos al DAO para guardarlo en MySQL (le pondrá estado = "operativo")
				DaoArticulo daoArt = new DaoArticulo();
				daoArt.grabar(art);

				System.out.println("Artículo insertado correctamente en estado operativo.");
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// 7. Cerramos siempre la conexión pase lo que pase
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}

}
