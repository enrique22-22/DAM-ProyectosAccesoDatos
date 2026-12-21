package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

//import java.math.BigDecimal;

//--- FECHAS EN EL POJO (NUNCA java.sql.Date) ---
//import java.time.LocalDate;       // DATE sin hora
//import java.util.Date;            // DATE antiguo
//(Cambiar tipo en atributo, constructor con parámetros, getter y setter; o regenerar con Source -> Generate)

//--- ORDENACIÓN (Comparable, ej. Departamento.java) ---
//public class Libro implements Comparable<Libro> {
//@Override
//public int compareTo(Libro other) {
//  return this.isbn.compareTo(other.isbn);
//  // Si la PK fuera Integer: return Integer.compare(this.id, other.id);
//}

//--- RECORDATORIO ---
//1. Campos numéricos SIEMPRE wrapper (Integer, Double) para admitir null.
//2. equals / hashCode SIEMPRE solo con la PK usando Objects.equals y Objects.hash.

public class Libro {

	private String isbn;
	private String titulo;
	private String autor;
	private Integer numPaginas;
	//private BigDecimal precio;
	private LocalDateTime fechaAlta;
	// private LocalDate fechaAlta; // Si es DATE (sin hora)
	// private Date fechaAlta; // Si es DATE antiguo (java.util.Date)
	
	public Libro() {
		super();
		// TODO Auto-generated constructor stub
	}
	

	public Libro(String isbn, String titulo, String autor, Integer numPaginas, LocalDateTime fechaAlta) {
		super();
		this.isbn = isbn;
		this.titulo = titulo;
		this.autor = autor;
		this.numPaginas = numPaginas;
		this.fechaAlta = fechaAlta;
	}
	
	// public Libro(String isbn, String titulo, String autor, Integer numPaginas, LocalDate fechaAlta) {
	// public Libro(String isbn, String titulo, String autor, Integer numPaginas, Date fechaAlta) {
	

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public Integer getNumPaginas() {
		return numPaginas;
	}

	public void setNumPaginas(Integer numPaginas) {
		this.numPaginas = numPaginas;
	}

	public LocalDateTime getFechaAlta() {
		return fechaAlta;
	}

	public void setFechaAlta(LocalDateTime fechaAlta) {
		this.fechaAlta = fechaAlta;
	}


	@Override
	public int hashCode() {
		return Objects.hash(isbn);
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Libro other = (Libro) obj;
		return Objects.equals(isbn, other.isbn);
	}


	@Override
	public String toString() {
		return "Libro [isbn=" + isbn + ", titulo=" + titulo + ", autor=" + autor + ", numPaginas=" + numPaginas
				+ ", fechaAlta=" + fechaAlta + "]";
	}
	
	
	
}
