package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
						rs.getString(2),rs.getString(3)});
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

	
	//INFORMES--------------------------------------------------------------------------------------
	
		// d3. Cuantos articulos ha dado de alta cada profesor (nombre profesor, departamento, total)
		public List<String> cont_articulos() throws BusinessException {
			List<String> result = new ArrayList<String>();
			Connection con = ConexionJdbc.getConnection();
			PreparedStatement pstm = null;
			ResultSet rs = null;
			try {
				String sql = "SELECT u.nombre, u.apellido1, d.nombre AS dept, COUNT(*) AS total "
						+ "FROM articulo a JOIN usuario u ON a.usuarioalta = u.idusuario "
						+ "LEFT JOIN departamento d ON u.departamento = d.iddepartamento "
						+ "WHERE u.tipo = 1 "
						+ "GROUP BY u.idusuario, u.nombre, u.apellido1, d.nombre "
						+ "ORDER BY total DESC";
				pstm = con.prepareStatement(sql);
				rs = pstm.executeQuery();
				while (rs.next()) {
					result.add(rs.getString("nombre") + " " + rs.getString("apellido1")
							+ " | " + rs.getString("dept") + " | " + rs.getInt("total"));
				}
				return result;
			} catch (SQLException e) {
				throw new BusinessException("Error al consultar");
			} finally {
				ConexionJdbc.cerrar(pstm);
			}
		}
		
		
		// d1. id, numserie y estado filtrando por departamento y/o espacio (null = sin filtro)
				// Devuelve una lista de POJOs Articulo con solo esos 3 campos rellenos
				public List<Articulo> listar_filtro_art(Integer departamento, Integer espacio) throws BusinessException {
					List<Articulo> result = new ArrayList<Articulo>();
					Connection con = ConexionJdbc.getConnection();
					PreparedStatement pstm = null;
					ResultSet rs = null;
					try {						
						String sql = "SELECT idarticulo, numserie, estado FROM articulo WHERE 1=1 ";
						if (departamento != null) sql += "AND departamento=? ";
						if (espacio != null) sql += " AND espacio = ?";
						sql += " ORDER BY idarticulo";
						pstm = con.prepareStatement(sql);
						int i = 1;
						if (departamento != null) pstm.setInt(i++, departamento);
						if (espacio != null) pstm.setInt(i++, espacio);
						rs = pstm.executeQuery();
						while (rs.next()) {
							Articulo a = new Articulo();
							a.setIdArticulo(rs.getInt("idarticulo"));
							a.setNumserie(rs.getString("numserie"));
							a.setEstado(rs.getString("estado"));
							result.add(a);
						}
						return result;
					} catch (SQLException e) {
						e.printStackTrace();
						throw new BusinessException("Error al consultar");
					} finally {
						ConexionJdbc.cerrar(pstm);
					}
				}

					// d2. id, numserie y descripcion del modelo filtrando por departamento y/o fecha de alta (null = sin filtro)
					public List<Object[]> listar_filtro_dept_fecha(Integer departamento, java.sql.Date fechaalta) throws BusinessException {
						List<Object[]> result = new ArrayList<Object[]>();
						Connection con = ConexionJdbc.getConnection();
						PreparedStatement pstm = null;
						ResultSet rs = null;
						try {
							String sql = "SELECT a.idarticulo, a.numserie, m.descripcion "
									+ "FROM articulo a JOIN modeloarticulo m ON a.modelo = m.idmodeloarticulo WHERE 1=1 ";
							if (departamento != null) sql += "AND a.departamento = ? ";
							if (fechaalta != null) sql += "AND a.fechaalta = ? ";
							sql += "ORDER BY a.idarticulo";
							pstm = con.prepareStatement(sql);
							int i = 1;
							if (departamento != null) pstm.setInt(i++, departamento);
							if (fechaalta != null) pstm.setDate(i++, fechaalta);
							rs = pstm.executeQuery();
							while (rs.next()) {
								result.add(new Object[] { rs.getInt("idarticulo"),
										rs.getString("numserie"), rs.getString("descripcion") });
							}
							return result;
						} catch (SQLException e) {
							e.printStackTrace();
							throw new BusinessException("Error al consultar");
						} finally {
							ConexionJdbc.cerrar(pstm);
						}
					}
}
			