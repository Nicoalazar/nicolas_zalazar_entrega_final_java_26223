// URL de la API REST (Spring Boot). Si la página se sirve desde la misma app
// (http://localhost:8080) es el mismo origen; si se abre con Live Server, entra en juego CORS.
const API_URL = "http://localhost:8080/api";

document.addEventListener("DOMContentLoaded", () => {
  // Productos traídos de la API, para buscarlos por id al agregarlos al carrito
  let productos = [];

  // ---------- PRODUCTOS ----------

  function obtenerProductos(nombre) {
    const url = nombre
      ? `${API_URL}/productos/buscar?nombre=${encodeURIComponent(nombre)}`
      : `${API_URL}/productos`;

    fetch(url)
      .then((response) => {
        if (!response.ok) {
          throw new Error("La API de productos no está disponible");
        }
        return response.json();
      })
      .then((data) => {
        productos = data;
        cargarProductos(data);
      })
      .catch((error) => {
        console.error("Error al obtener productos", error);
        document.getElementById("productos-container").innerHTML =
          '<p class="text-danger">No se pudieron cargar los productos. ¿Está corriendo la API?</p>';
      });
  }

  function cargarProductos(data) {
    const productosContainer = document.getElementById("productos-container");
    productosContainer.innerHTML = "";

    if (data.length === 0) {
      productosContainer.innerHTML =
        '<p class="text-muted">No se encontraron productos</p>';
      return;
    }

    data.forEach((producto) => {
      const descripcion = producto.descripcion || "";
      const shortDescription =
        descripcion.split(" ").slice(0, 5).join(" ") + "...";
      const sinStock = producto.stock <= 0;
      const categoria = producto.categoria ? producto.categoria.nombre : "";

      productosContainer.innerHTML += `
        <div class="card">
          <img src="${escapar(producto.imagenUrl)}" class="card-img-top" alt="${escapar(producto.nombre)}">
          <div class="card-body">
            <h5 class="card-title">${escapar(producto.nombre)}</h5>
            <p class="card-text"><small class="text-muted">${escapar(categoria)}</small></p>
            <p class="card-text short-description">${escapar(shortDescription)}</p>
            <p class="card-text full-description" style="display: none;">${escapar(descripcion)}</p>
            <button class="btn btn-link" onclick="toggleDescription(this)">Ver descripción</button>
            <p class="card-text">$${producto.precio.toFixed(2)}</p>
            <p class="card-text"><small>Stock: ${producto.stock}</small></p>
            <button class="btn btn-primary" onclick="addToCart(${producto.id}, this)" ${
        sinStock ? "disabled" : ""
      }>${sinStock ? "Sin stock" : "Agregar al carrito"}</button>
          </div>
        </div>
      `;
    });
  }

  document.getElementById("form-busqueda").addEventListener("submit", (e) => {
    e.preventDefault();
    const nombre = document.getElementById("input-busqueda").value.trim();
    obtenerProductos(nombre);
  });

  // ---------- USUARIOS ----------

  function obtenerUsuarios() {
    fetch(`${API_URL}/usuarios`)
      .then((response) => response.json())
      .then((usuarios) => {
        const select = document.getElementById("select-usuario");
        select.innerHTML = "";
        usuarios.forEach((usuario) => {
          select.innerHTML += `<option value="${usuario.id}">${escapar(usuario.nombre)}</option>`;
        });
        updateCartUI();
      })
      .catch((error) => console.error("Error al obtener usuarios", error));
  }

  // ---------- CARRITO (vive en localStorage) ----------

  window.addToCart = function (id, button) {
    const producto = productos.find((p) => p.id === id);
    if (!producto) return;

    let cart = JSON.parse(localStorage.getItem("cart")) || [];
    let existingProduct = cart.find((product) => product.id === id);
    if (existingProduct) {
      existingProduct.quantity++;
    } else {
      cart.push({
        id: producto.id,
        image: producto.imagenUrl,
        title: producto.nombre,
        price: producto.precio,
        quantity: 1,
      });
    }
    localStorage.setItem("cart", JSON.stringify(cart));
    updateCartUI();

    // Cambiar el texto del botón
    button.textContent = "Agregado";
    button.disabled = true;
    setTimeout(() => {
      button.textContent = "Agregar al carrito";
      button.disabled = false;
    }, 1000);
  };

  window.toggleDescription = function (button) {
    const fullDescription = button.previousElementSibling;
    const shortDescription = fullDescription.previousElementSibling;
    if (fullDescription.style.display === "none") {
      fullDescription.style.display = "block";
      shortDescription.style.display = "none";
      button.textContent = "Ocultar descripción";
    } else {
      fullDescription.style.display = "none";
      shortDescription.style.display = "block";
      button.textContent = "Ver descripción";
    }
  };

  // FUNCIÓN UPDATECARTUI PARA MOSTRAR TARJETAS
  function updateCartUI() {
    const cart = JSON.parse(localStorage.getItem("cart")) || [];
    const carritoItems = document.getElementById("carrito-items");
    const hayUsuario = document.getElementById("select-usuario").value !== "";
    carritoItems.innerHTML = "";
    let total = 0;

    if (cart.length === 0) {
      carritoItems.innerHTML =
        '<li class="text-center text-muted w-100">Tu carrito está vacío</li>';
      document.getElementById("realizar-compra").disabled = true;
    } else {
      document.getElementById("realizar-compra").disabled = !hayUsuario;

      cart.forEach((item) => {
        const cartItemHTML = `
          <li class="cart-item">
            <img src="${escapar(item.image)}" alt="${escapar(item.title)}">
            <div class="card-body">
              <h6 class="card-title">${escapar(item.title)}</h6>
              <p class="card-text">Cantidad: <strong>${item.quantity}</strong></p>
              <p class="card-text">Precio unitario: ${item.price.toFixed(2)}</p>
              <p class="card-text">Subtotal: <strong>${(
                item.price * item.quantity
              ).toFixed(2)}</strong></p>
              <button class="btn btn-sm btn-danger" onclick="removeFromCart(${item.id})">
                Eliminar
              </button>
            </div>
          </li>
        `;
        carritoItems.innerHTML += cartItemHTML;
        total += item.price * item.quantity;
      });
    }

    const cantidad = cart.reduce((sum, item) => sum + item.quantity, 0);
    document.getElementById("carrito-total").textContent = total.toFixed(2);
    document.getElementById("cart-counter").textContent = cantidad;
    document.getElementById("cart-counter-nav").textContent = cantidad;
  }

  // FUNCIÓN PARA ELIMINAR PRODUCTOS INDIVIDUALES
  window.removeFromCart = function (id) {
    let cart = JSON.parse(localStorage.getItem("cart")) || [];
    cart = cart.filter((item) => item.id !== id);
    localStorage.setItem("cart", JSON.stringify(cart));
    updateCartUI();
  };

  document.getElementById("vaciar-carrito").addEventListener("click", () => {
    localStorage.removeItem("cart");
    updateCartUI();
  });

  // ---------- COMPRA: envía el carrito a POST /api/pedidos ----------
  document.getElementById("realizar-compra").addEventListener("click", () => {
    const cart = JSON.parse(localStorage.getItem("cart")) || [];
    if (cart.length === 0) {
      alert("Tu carrito está vacío");
      return;
    }

    // Mismo formato que el JSON de ejemplo de la consigna
    const pedido = {
      usuarioId: Number(document.getElementById("select-usuario").value),
      itemsPedido: cart.map((item) => ({
        productoId: item.id,
        cantidad: item.quantity,
      })),
    };

    fetch(`${API_URL}/pedidos`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(pedido),
    })
      .then(async (response) => {
        const data = await response.json();
        if (!response.ok) {
          // La API responde { mensaje: "..." } ante errores (400, 404)
          throw new Error(data.mensaje || "No se pudo realizar el pedido");
        }
        return data;
      })
      .then((pedidoCreado) => {
        document.getElementById("modal-total").textContent =
          pedidoCreado.total.toFixed(2);
        document.getElementById("modal-pedido-id").textContent = pedidoCreado.id;
        document.getElementById("modal-estado").textContent = pedidoCreado.estado;

        const modal = new bootstrap.Modal(
          document.getElementById("compraExitosaModal")
        );
        modal.show();

        // Recién ahora, con el pedido guardado, se vacía el carrito
        localStorage.removeItem("cart");
        updateCartUI();
        obtenerProductos(); // para mostrar el stock actualizado
      })
      .catch((error) => alert(error.message));
  });

  document
    .getElementById("select-usuario")
    .addEventListener("change", updateCartUI);

  // Evita que un texto con < o > se interprete como HTML
  function escapar(texto) {
    const div = document.createElement("div");
    div.textContent = texto ?? "";
    return div.innerHTML.replace(/"/g, "&quot;");
  }

  obtenerProductos();
  obtenerUsuarios();
  updateCartUI();
});
