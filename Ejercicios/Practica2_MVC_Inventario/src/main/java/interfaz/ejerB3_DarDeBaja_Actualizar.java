package interfaz;

import java.util.Scanner;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Articulo;

public class ejerB3_DarDeBaja_Actualizar {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		Articulo art = null;
		DaoArticulo daoArticulo = null;
		Scanner sc = new Scanner(System.in);

		try {
			// 1. Pedimos por teclado el ID del artículo a retirar y el ID del usuario que lo retira
			System.out.print("ID del artículo a dar de baja: ");
			Integer id = sc.nextInt();

			System.out.print("ID del usuario que realiza la baja: ");
			Integer usuarioBaja = sc.nextInt();

			// 2. Abrimos la conexión con MySQL
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			// 3. Creamos el POJO Articulo y cargamos los dos datos que necesita dar_baja()
			art = new Articulo();
			art.setIdArticulo(id);
			art.setUsuariobaja(usuarioBaja);

			// 4. Ejecutamos la baja en el DAO
			daoArticulo = new DaoArticulo();
			daoArticulo.dar_baja(art);

			System.out.println("Artículo retirado correctamente.");

		} catch (BusinessException e) {
			// 5. Si el artículo no existe o ya estaba retirado, mostramos el aviso limpio
			System.out.println("Aviso: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// 6. Cerramos siempre la conexión
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}
	}

}
