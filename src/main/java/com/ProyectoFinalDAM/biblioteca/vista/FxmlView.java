package com.ProyectoFinalDAM.biblioteca.vista;

import java.util.ResourceBundle;

public enum FxmlView {

	LOGIN {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("login.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/Login.fxml";
		}

	},
	REGISTRO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("registro.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/RegistrarUsuario.fxml";
		}

	},
	MENU_LECTOR {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("menuLector.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/MenuLector.fxml";
		}

	},
	MENU_BIBLIOTECARIO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("menuBibliotecario.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/MenuBibliotecario.fxml";
		}

	},
	MENU_ADMIN {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("menuAdministrador.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/MenuAdministrador.fxml";
		}

	},
	REGISTRO_LIBRO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("registroLibro.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/RegistrarLibro.fxml";
		}

	},
	SOLICITAR_PRESTAMO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("solicitudPrestamo.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/SolicitarPrestamo.fxml";
		}

	},
	MODIFICAR_LIBRO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("modificarLibro.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/ModificarLibro.fxml";
		}

	},
	BORRAR_LIBRO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("borrarLibro.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/BorrarLibro.fxml";
		}

	},
	CREAR_USUARIO {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("crearUsuario.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/CrearUsuario.fxml";
		}

	},
	MODIFICAR_CLIENTE {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("modificarCliente.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/ModificarCliente.fxml";
		}

	},
	DAR_DE_BAJA {
		@Override
		public String getTitle() {
			return getStringFromResourceBundle("darDeBaja.title");
		}

		@Override
		public String getFxmlFile() {
			return "/fxml/DarDeBajaUsuario.fxml";
		}

	},
	MODIFICAR_USUARIO {
	    @Override
	    public String getTitle() {
	        return getStringFromResourceBundle("modificarUsuario.title");
	    }

	    @Override
	    public String getFxmlFile() {
	        return "/fxml/ModificarUsuario.fxml";
	    }
	},
	DEVOLVER_LIBRO {
	    @Override
	    public String getTitle() {
	        return getStringFromResourceBundle("devolverLibro.title");
	    }

	    @Override
	    public String getFxmlFile() {
	        return "/fxml/DevolverLibro.fxml";
	    }
	},
	PRORROGAR_PRESTAMO {
	    @Override
	    public String getTitle() {
	        return getStringFromResourceBundle("prorrogarPrestamo.title");
	    }

	    @Override
	    public String getFxmlFile() {
	        return "/fxml/ProrrogarPrestamo.fxml";
	    }
	},
	VER_LIBROS_ALQUILADOS {
	    @Override
	    public String getTitle() {
	        return getStringFromResourceBundle("verLibrosAlquilados.title");
	    }

	    @Override
	    public String getFxmlFile() {
	        return "/fxml/VerLibrosAlquilados.fxml";
	    }
	};

	public abstract String getTitle();

	public abstract String getFxmlFile();

	String getStringFromResourceBundle(String key) {
		return ResourceBundle.getBundle("Bundle").getString(key);
	}

}