package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Departamento;

public class DaoDepartamento extends DaoGenerico<Departamento, Integer> {

	// Método auxiliar para traducir el NOMBRE de un departamento a su ID numérico
		public Integer buscarNombre(String nombre) throws BusinessException {
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			Integer result = null; // Si no existe ese nombre en la BD, devolverá null

			try {
				// 1. Cogemos la conexión que dejó abierta la Interfaz
				Connection con = ConexionJdbc.getConnection();

				// 2. Buscamos el iddepartamento que corresponda a ese nombre
				String sql = "select iddepartamento from departamento where nombre=?";
				pstmt = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_SENSITIVE, ResultSet.CONCUR_UPDATABLE);
				pstmt.setString(1, nombre);
				rs = pstmt.executeQuery();

				// 3. Si encuentra una fila con ese nombre, guardamos su ID numérico
				if (rs.first()) {
					result = rs.getInt("iddepartamento");
				}
			} catch (SQLException e) {
				e.printStackTrace();
				throw new BusinessException("Error al buscar el departamento");
			} finally {
				// 4. Cerramos ResultSet y PreparedStatement (la Connection la cierra la Interfaz)
				ConexionJdbc.cerrar(rs);
				ConexionJdbc.cerrar(pstmt);
			}
			return result;
		}
}

