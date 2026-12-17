package interfaz;

import java.util.List;

import dao.DaoArticulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;

// d3. Cuantos articulos ha dado de alta cada profesor (nombre, departamento, total)
public class exerd3 {

	public static void main(String[] args) {
		ConexionJdbc conJdbc = null;
		try {
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesInventario");
			conJdbc.conectar();

			List<String> lista = new DaoArticulo().cont_articulos();
			if (lista.isEmpty()) {
				System.out.println("Ningún profesor ha dado de alta artículos");
			}
			System.out.println("Profesor | Departamento | Artículos dados de alta");
			for (String linea : lista) {
				System.out.println(linea);
			}
		} catch (BusinessException e) {
			System.out.println(e.getMessage());
		} finally {
			if (conJdbc != null) conJdbc.desconectar();
		}
	}
}
