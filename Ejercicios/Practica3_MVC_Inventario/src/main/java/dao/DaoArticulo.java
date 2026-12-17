package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import pojos.Articulo;
import excepciones.BusinessException;
import jdbc.ConexionJdbc;


public class DaoArticulo extends DaoGenerico<Articulo, Integer>{
	
	
public void grabar(Articulo a) throws BusinessException {
	Connection con = ConexionJdbc.getConnection();
	PreparedStatement pstm = null;
	ResultSet rs = null;
	try{
		//Preparar para la inserci�n
		String sql = "INSERT INTO articulo "
				+ "(idarticulo, numserie, estado, fechaalta, usuarioalta, "
				+ "modelo, departamento, espacio) "
				+ "VALUES (?,?,?,?,?,?,?,?)";		
		pstm = con.prepareStatement(sql);
		pstm.setInt(1,a.getIdArticulo());
		pstm.setString(2,a.getNumserie());
		pstm.setString(3,"operativo");
		pstm.setDate(4,new java.sql.Date(a.getFechaalta().getTime()));	
		//Opci�n 2 insertar fecha	pstm.setObject(4,a.getFechaalta());
	//Los Integer introducirlos como null utilizar setObject
		pstm.setObject(5,a.getUsuarioalta());
		pstm.setObject(6,a.getModelo());
		pstm.setObject(7,a.getDepartamento());
		pstm.setObject(8,a.getEspacio());
		//insertar
		pstm.executeUpdate();
		
		
	} catch (SQLException e){
		e.printStackTrace();
		throw new BusinessException("Error al insertar");
	} finally{
		ConexionJdbc.cerrar(pstm);
	}
}

	@Override
	public void actualizar(Articulo a) throws BusinessException {

		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try{
			//Preparar la actualizaci�n.
			String sql = "UPDATE articulo "
					+ " SET numserie= ?, estado = ?, fechaalta= ?, fechabaja= ?,"
					+ " usuarioalta = ?, usuariobaja = ?, modelo = ?, departamento = ?, espacio = ?,"
					+ "dentrode = ?, observaciones = ?"
					+ " WHERE idarticulo = ?";
			
			pstm = con.prepareStatement(sql);
			pstm.setString(1,a.getNumserie());
			pstm.setString(2,a.getEstado());
			pstm.setDate(3,new java.sql.Date(a.getFechaalta().getTime()));
			pstm.setDate(4,new java.sql.Date(a.getFechabaja().getTime()));
			pstm.setInt(5,a.getUsuarioalta());
			pstm.setInt(6,a.getUsuariobaja());
			pstm.setInt(7,a.getModelo());
			pstm.setInt(8,a.getDepartamento());
			pstm.setInt(9,a.getEspacio());
			pstm.setInt(10,a.getDentrode());
			pstm.setString(11,a.getObservaciones());
			pstm.setInt(12,a.getIdArticulo());
			
			//Ejecutar la actualizacion
			pstm.executeUpdate();

		} catch (SQLException e){
			throw new BusinessException("Error al actualizar");
		} finally{
			ConexionJdbc.cerrar(pstm);
		}
	}

	/*@Override
	public void grabarOActualizar(Articulo a) throws BusinessException {
		if(buscarPorId(a.getIdArticulo())!=null) grabar(a);
		else actualizar(a);
	}
*/

	@Override
	public void borrar(Articulo a) throws BusinessException {
		borrar(a.getIdArticulo());
	}

	@Override
	public void borrar(Integer id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try{
			String sql = "DELETE FROM articulo WHERE idarticulo= ?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, id);
			pstm.executeUpdate();
		} catch (SQLException e){
			throw new BusinessException("Error al eliminar");
		} finally{
			ConexionJdbc.cerrar(pstm);
		}
	}

	@Override
	public Articulo buscarPorId(Integer id)  throws BusinessException {
		Articulo a = null;
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try{
			String sql = "SELECT * FROM articulo WHERE idarticulo=?";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, id);
			rs = pstm.executeQuery();
			if (rs.first()){
				a  = new Articulo();
				
				a.setIdArticulo(rs.getInt("idarticulo"));
				a.setNumserie(rs.getString("numserie"));
				a.setEstado(rs.getString("estado"));
				a.setFechaalta(rs.getDate("fechaalta"));
				a.setFechabaja(rs.getDate("fechabaja"));
				a.setUsuarioalta(rs.getInt("usuarioalta"));
				a.setUsuariobaja(rs.getInt("usuariobaja"));
				a.setModelo(rs.getInt("modelo"));
				a.setDepartamento(rs.getInt("departamento"));
				a.setEspacio(rs.getInt("espacio"));
				a.setDentrode(rs.getInt("dentrode"));
				a.setObservaciones(rs.getString("observaciones"));
			}
			return a;
		} catch (SQLException e){
			throw new BusinessException("Error al consultar");
		} finally{
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	
	@Override
	public List<Articulo> buscarTodos()  throws BusinessException {
		List<Articulo> result = new ArrayList<Articulo>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try{
			String sql = "SELECT * FROM articulo ORDER BY idarticulo";
			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();
			while(rs.next()){
				Articulo a  = new Articulo();
				
				a.setIdArticulo(rs.getInt("idarticulo"));
				a.setNumserie(rs.getString("numserie"));
				a.setEstado(rs.getString("estado"));
				a.setFechaalta(rs.getDate("fechaalta"));
				a.setFechabaja(rs.getDate("fechabaja"));
				a.setUsuarioalta(rs.getInt("usuarioalta"));
				a.setUsuariobaja(rs.getInt("usuariobaja"));
				a.setModelo(rs.getInt("modelo"));
				a.setDepartamento(rs.getInt("departamento"));
				a.setEspacio(rs.getInt("espacio"));
				//a.setDentrode(rs.getInt("dentrode"));
				a.setObservaciones(rs.getString("observaciones"));

				
				result.add(a);
			}
			return result;
			
		} catch (SQLException e){
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally{
			ConexionJdbc.cerrar(pstm);
		}
	}
	public void actualizar_estado(Articulo a) throws BusinessException {
		ResultSet rs = null;
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			// Preparar la actualizacion. metodo buscarPorId
			String sql = " select * from articulo WHERE idarticulo = ? ";
			pstm = con.prepareStatement(sql);
			pstm.setInt(1, a.getIdArticulo());
			// Ejecutar la actualizacion
			rs = pstm.executeQuery();
			if (rs.first()) {
				String estado = rs.getString("estado");
				if ((estado.equals("operativo") && a.getEstado().equals("retirado"))
						|| (estado.equals("mantenimiento") && a.getEstado().equals("retirado"))) {
					throw new BusinessException("No se puede actualizar a retirado");
				} else if ((estado.equals("retirado") && a.getEstado().equals("operativo"))
						|| (estado.equals("retirado") && a.getEstado().equals("mantenimiento"))) {
					throw new BusinessException("No se puede actualizar si ya está retirado");

				} else {
					sql = "UPDATE articulo SET  estado = ? WHERE idarticulo = ?";

					pstm = con.prepareStatement(sql);
					pstm.setString(1, a.getEstado());
					pstm.setInt(2, a.getIdArticulo());
					pstm.executeUpdate();
				}
			} else
				throw new BusinessException("No existe un artículo con este id");

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	public List<Object[]> listarArticulos_alta_prof() throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		List<Object[]> result = new ArrayList<Object[]>();
		//d3. Llistar quants artícles ha donat d’alta cada professor, mostrar el nom del professor
		//i el nom del departament.
		try {
        // Podemos añadir más pares
		//  lista.add(new Object[]{"Foo", "Bar"});
			String sql = "SELECT count(*),u.nombre,d.nombre "
					+ "FROM articulo a join usuario u on a.usuarioalta=u.idusuario"
					+ " join departamento d on u.departamento=d.iddepartamento"
					+ " group by a.usuarioalta ";
			pstm = con.prepareStatement(sql);
			rs = pstm.executeQuery();		
			while (rs.next()) {
						result.add(new Object[]{rs.getDouble(1),
						rs.getString("u.nombre"),rs.getString("d.nombre")});
			}
			return result;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	public void dar_baja(Articulo a) throws BusinessException {

		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			// Preparar la actualizacion.
			String sql = "UPDATE articulo " + " SET fechabaja=curdate()," + " usuariobaja = ?, estado='retirado'"
					+ " WHERE idarticulo = ? ";

			pstm = con.prepareStatement(sql);

			pstm.setInt(1, a.getUsuariobaja());
			pstm.setInt(2, a.getIdArticulo());

			// Ejecutar la actualizacion
			pstm.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al dar de baja");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}


	public List<Articulo> informeD1(Integer departamento, Integer espacio) throws BusinessException {

		// 1. Creamos la lista vacía donde iremos metiendo los artículos que devuelva la consulta.
		//    Si ningún artículo cumple el filtro, se devolverá esta lista vacía (nunca null)
		List<Articulo> result = new ArrayList<Articulo>();

		// 2. Pedimos la conexión activa que previamente abrió la clase de la interfaz
		Connection con = ConexionJdbc.getConnection();

		// 3. Declaramos PreparedStatement y ResultSet a null fuera del try
		//    para poder cerrarlos de forma segura en el bloque finally
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			// 4. Consulta SQL base con el truco "WHERE 1=1":
			//    Como 1=1 siempre es verdadero, nos permite ir pegando condiciones "AND ..."
			//    sin tener que comprobar cuál es la primera condición que lleva WHERE
			String sql = "SELECT idarticulo, numserie, estado FROM articulo WHERE 1=1";
			
			// 5. Construcción dinámica del SQL:
			//    Solo añadimos la condición de departamento si el usuario introdujo un valor (no es null)
			if (departamento != null) sql += " AND departamento = ?";
			//    Solo añadimos la condición de espacio si el usuario introdujo un valor (no es null)
			if (espacio != null) sql += " AND espacio = ?";
			
			// 6. Ordenamos los resultados por idarticulo para que salgan limpios
			sql += " ORDER BY idarticulo";

			// 7. Preparamos la sentencia SQL ya montada (puede tener 0, 1 o 2 interrogantes '?')
			pstm = con.prepareStatement(sql);

			// 8. Contador dinámico para saber qué posición de interrogante (?) toca rellenar:
			int i = 1;
			//    Si hay departamento, ocupa el interrogante 1 (y el contador i sube a 2)
			if (departamento != null) pstm.setInt(i++, departamento);
			//    Si hay espacio:
			//    - Si antes hubo departamento, i vale 2 -> ocupa el interrogante 2
			//    - Si departamento era null, i sigue valiendo 1 -> ocupa el interrogante 1
			if (espacio != null) pstm.setInt(i++, espacio);

			// 9. Ejecutamos la consulta SELECT y guardamos la tabla de resultados en rs
			rs = pstm.executeQuery();

			// 10. Recorremos fila a fila todos los resultados devueltos por MySQL
			while (rs.next()) {
				// Creamos un POJO Articulo vacío por cada fila
				Articulo a = new Articulo();
				// Rellenamos únicamente las 3 columnas que pide el enunciado (el resto quedan a null)
				a.setIdArticulo(rs.getInt("idarticulo"));
				a.setNumserie(rs.getString("numserie"));
				a.setEstado(rs.getString("estado"));
				// Añadimos el artículo ya montado a la lista de resultados
				result.add(a);
			}

			// 11. Devolvemos la lista completa a la clase de la interfaz que llamó al método
			return result;

		} catch (SQLException e) {
			// 12. Si falla algo en MySQL o en JDBC, transformamos el error técnico en BusinessException
			throw new BusinessException("Error al consultar");
		} finally {
			// 13. Cerramos siempre el ResultSet y el PreparedStatement para liberar memoria.
			//     OJO: La Connection NO se cierra aquí porque la gestiona la Interfaz
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	
	// INFORME d.2: Obtener id, numserie y descripción del modelo,
	public List<String> informeD2(Integer departamento, LocalDate fechaAlta) throws BusinessException {

		// 1. Creamos la lista de String vacía donde guardaremos cada fila ya formateada.
		//    Usamos List<String> (y no List<Articulo>) porque mezclamos datos de dos tablas:
		//    'articulo' y 'modelo' (la descripción del modelo no existe en el POJO Articulo)
		List<String> result = new ArrayList<String>();

		// 2. Pedimos la conexión activa que previamente abrió la clase de la interfaz
		Connection con = ConexionJdbc.getConnection();

		// 3. Declaramos PreparedStatement y ResultSet a null fuera del try
		//    para poder cerrarlos de forma segura en el bloque finally
		PreparedStatement pstm = null;
		ResultSet rs = null;

		try {
			// 4. Consulta SQL base:
			//    - Hacemos LEFT JOIN con 'modelo' para traer m.descripcion sin perder artículos
			//      que pudieran tener el campo modelo a NULL
			//    - Usamos alias (a = articulo, m = modelo) para indicar de qué tabla sale cada columna
			//    - Arrancamos con "WHERE 1=1" para poder enganchar filtros "AND ..." dinámicamente
			String sql = "SELECT a.idarticulo, a.numserie, m.descripcion "
					+ "FROM articulo a "
					+ "LEFT JOIN modeloarticulo m ON a.modelo = m.idmodeloarticulo "
					+ "WHERE 1=1";

			// 5. Construcción dinámica del SQL:
			//    Solo añadimos el filtro de departamento si no viene a null
			if (departamento != null) {
				sql += " AND a.departamento = ?";
			}
			//    Solo añadimos el filtro de fecha de alta si no viene a null
			if (fechaAlta != null) {
				sql += " AND a.fechaalta = ?";
			}

			// 6. Ordenamos los resultados por el ID del artículo
			sql += " ORDER BY a.idarticulo";

			// 7. Preparamos la sentencia SQL (tendrá 0, 1 o 2 interrogantes '?' según los filtros)
			pstm = con.prepareStatement(sql);

			// 8. Contador dinámico para asignar cada interrogante (?) en su posición exacta:
			int i = 1;
			//    Si hay departamento, ocupa el '?' número 1 (y el contador i pasa a valer 2)
			if (departamento != null) {
				pstm.setInt(i++, departamento);
			}
			//    Si hay fecha de alta:
			//    - Ocupa el '?' número 2 si antes hubo departamento
			//    - Ocupa el '?' número 1 si departamento era null
			//    Convertimos LocalDate -> java.sql.Date porque en MySQL 'fechaalta' es de tipo DATE
			if (fechaAlta != null) {
				pstm.setDate(i++, java.sql.Date.valueOf(fechaAlta));
			}

			// 9. Ejecutamos la consulta SELECT y recorremos fila a fila los resultados
			rs = pstm.executeQuery();
			while (rs.next()) {
				// Montamos la línea con los 3 datos pedidos separados por barras verticales
				result.add(rs.getInt("idarticulo") + " | "
						+ rs.getString("numserie") + " | "
						+ rs.getString("descripcion"));
			}

			// 10. Devolvemos la lista completa a la interfaz
			return result;

		} catch (SQLException e) {
			// 11. Convertimos cualquier fallo técnico de SQL en nuestra excepción de negocio
			e.printStackTrace();
			throw new BusinessException("Error al consultar el informe d2");
		} finally {
			// 12. Cerramos siempre ResultSet y PreparedStatement (la Connection la cierra la Interfaz)
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	//INFORMES--------------------------------------------------------------------------------------
	
	// INFORME d.3: Listar cuántos artículos ha dado de alta cada profesor,
		// mostrando el nombre del profesor, su departamento y el conteo total
		public List<String> cont_articulos() throws BusinessException {

			// 1. Lista de String donde guardaremos cada fila ya montada.
			//    No devuelve List<Articulo> porque mezclamos columnas de 3 tablas distintas
			//    ('articulo', 'usuario' y 'departamento') junto con un cálculo matemático (COUNT)
			List<String> result = new ArrayList<String>();

			// 2. Pedimos la conexión activa que previamente abrió la clase de la interfaz
			Connection con = ConexionJdbc.getConnection();

			// 3. Declaramos PreparedStatement y ResultSet fuera del try para cerrarlos en el finally
			PreparedStatement pstm = null;
			ResultSet rs = null;

			try {
				// 4. Consulta SQL con agrupación:
				//    - u.nombre, u.apellido1: datos del profesor
				//    - d.nombre AS dept: le ponemos el alias 'dept' para diferenciarlo de 'u.nombre'
				//    - COUNT(*) AS total: cuenta cuántas filas (artículos) tiene cada profesor
				String sql = "SELECT u.nombre, u.apellido1, d.nombre AS dept, COUNT(*) AS total "
						// Unimos 'articulo' con 'usuario' usando la clave ajena 'usuarioalta'
						+ "FROM articulo a JOIN usuario u ON a.usuarioalta = u.idusuario "
						// Usamos LEFT JOIN con 'departamento' para no perder a ningún profesor
						// en caso de que alguno tuviera su departamento a NULL en la BD
						+ "LEFT JOIN departamento d ON u.departamento = d.iddepartamento "
						// Filtramos u.tipo = 1 porque en esta BD: 1 = Profesor, 2 = Alumno, 3 = PAS
						+ "WHERE u.tipo = 1 "
						// Al usar COUNT(*), es obligatorio agrupar por todas las columnas del SELECT
						// (incluimos u.idusuario por si hubiera dos profesores con el mismo nombre y apellido)
						+ "GROUP BY u.idusuario, u.nombre, u.apellido1, d.nombre "
						// Ordenamos de mayor a menor número de artículos dados de alta
						+ "ORDER BY total DESC";

				// 5. Preparamos y ejecutamos directamente (no hay parámetros '?' que rellenar)
				pstm = con.prepareStatement(sql);
				rs = pstm.executeQuery();

				// 6. Cada vuelta del bucle representa a un profesor distinto con su total calculado
				while (rs.next()) {
					result.add(rs.getString("nombre") + " " + rs.getString("apellido1")
							+ " | " + rs.getString("dept") + " | " + rs.getInt("total"));
				}

				// 7. Devolvemos la lista completa a la clase de la interfaz
				return result;

			} catch (SQLException e) {
				// 8. Transformamos cualquier fallo de SQL en nuestra excepción de negocio
				throw new BusinessException("Error al consultar");
			} finally {
				// 9. Cerramos tanto el ResultSet como el PreparedStatement (la Connection la cierra la Interfaz)
				ConexionJdbc.cerrar(rs);
				ConexionJdbc.cerrar(pstm);
			}
		}
}