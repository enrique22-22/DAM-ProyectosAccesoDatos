package interfaz;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

public class ejerB4_MantenimientoRetirados {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;
		DaoArticulo daoArticulo = null;

		try {
			// 1. Abrimos la conexión con MySQL leyendo nuestro fichero de propiedades
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			// 2. Instanciamos el DAO y ejecutamos la operación de mantenimiento
			daoArticulo = new DaoArticulo();
			int totalActualizados = daoArticulo.mantenimientoRetirados();

			// 3. Mostramos por consola el número de artículos que tenían fechabaja y se han corregido
			System.out.println("Mantenimiento completado. Artículos actualizados a 'retirado': " + totalActualizados);

		} catch (BusinessException e) {
			// 4. Si ocurre un error controlado de negocio, mostramos el mensaje limpio
			System.out.println("Aviso: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// 5. Pase lo que pase, cerramos siempre la conexión
			if (conJdbc != null) {
				conJdbc.desconectar();
			}
		}

	}

}
