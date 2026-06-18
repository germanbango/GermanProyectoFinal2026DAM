	package com.ProyectoFinalDAM.biblioteca.servicio;
	
	import java.util.List;
	
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.stereotype.Service;
	
	import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
	import com.ProyectoFinalDAM.biblioteca.repositorios.UsuarioRepositorio;
	
	
	
	@Service 
	public class UsuarioServicio {
	
		@Autowired
		private UsuarioRepositorio usuarioRepositorio;
		
		public Usuario guardar(Usuario entity) {
			return usuarioRepositorio.save(entity);
		}
		
		public Usuario actualizar(Usuario entity) {
			return usuarioRepositorio.save(entity);
		}
		
		public void borrar(Usuario entity ) {
			usuarioRepositorio.delete(entity);
		}
		
		public void borrarPorId(Long id) {
			usuarioRepositorio.deleteById(id);
		}
		
		public void borrarPorLote(List<Usuario> usuarios) {
			usuarioRepositorio.deleteAll(usuarios);
		}
		
		public Usuario encontrarPorId(Long id) {
			return usuarioRepositorio.findById(id).get();
		}
		
		public Usuario encontrarPorCorreoElectronico(String correo) {
			return usuarioRepositorio.findByCorreoElectronico(correo);
		}
		
		public List<Usuario> encontrarTodos() {
			return usuarioRepositorio.findAll();
		}
		
		public boolean autenticar(String correo, String password) {
			Usuario usuario = this.encontrarPorCorreoElectronico(correo);
			if (usuario == null) {
				return false;
			} else {
				if (password.equals(usuario.getContrasenia()))
					return true;
				else
					return false;
			}
		}
		
	}
