package pojos;

import java.util.Objects;

public class Socio {

	private String login;
	private String password;
	private String email;
	private String nombre;
	private String apellido1;
	private String apellido2;
	private String tipoSocio;
	private String estadoSocio;
	private String calle;
	private Integer numero;
	private String ciudad;
	private String codigoPostal;

	public Socio() {
	}

	public Socio(String login, String password, String email, String nombre, String apellido1,
			String apellido2, String tipoSocio, String estadoSocio, String calle, Integer numero,
			String ciudad, String codigoPostal) {
		this.login = login;
		this.password = password;
		this.email = email;
		this.nombre = nombre;
		this.apellido1 = apellido1;
		this.apellido2 = apellido2;
		this.tipoSocio = tipoSocio;
		this.estadoSocio = estadoSocio;
		this.calle = calle;
		this.numero = numero;
		this.ciudad = ciudad;
		this.codigoPostal = codigoPostal;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido1() {
		return apellido1;
	}

	public void setApellido1(String apellido1) {
		this.apellido1 = apellido1;
	}

	public String getApellido2() {
		return apellido2;
	}

	public void setApellido2(String apellido2) {
		this.apellido2 = apellido2;
	}

	public String getTipoSocio() {
		return tipoSocio;
	}

	public void setTipoSocio(String tipoSocio) {
		this.tipoSocio = tipoSocio;
	}

	public String getEstadoSocio() {
		return estadoSocio;
	}

	public void setEstadoSocio(String estadoSocio) {
		this.estadoSocio = estadoSocio;
	}

	public String getCalle() {
		return calle;
	}

	public void setCalle(String calle) {
		this.calle = calle;
	}

	public Integer getNumero() {
		return numero;
	}

	public void setNumero(Integer numero) {
		this.numero = numero;
	}

	public String getCiudad() {
		return ciudad;
	}

	public void setCiudad(String ciudad) {
		this.ciudad = ciudad;
	}

	public String getCodigoPostal() {
		return codigoPostal;
	}

	public void setCodigoPostal(String codigoPostal) {
		this.codigoPostal = codigoPostal;
	}

	@Override
	public int hashCode() {
		return Objects.hash(login);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Socio other = (Socio) obj;
		return Objects.equals(login, other.login);
	}

	@Override
	public String toString() {
		return "Socio [login=" + login + ", email=" + email + ", nombre=" + nombre
				+ ", apellido1=" + apellido1 + ", apellido2=" + apellido2
				+ ", tipoSocio=" + tipoSocio + ", estadoSocio=" + estadoSocio
				+ ", calle=" + calle + ", numero=" + numero + ", ciudad=" + ciudad
				+ ", codigoPostal=" + codigoPostal + "]";
	}
}
