/**
 * Controla el panel de productos sin dependencias externas: renderiza el catálogo,
 * envía operaciones CRUD a /api/productos y actualiza los indicadores de la interfaz.
 */

// Encapsular el código evita agregar variables y funciones al ámbito global del navegador.
(function () {
    'use strict';

    // Usa la API del mismo servidor en producción local; fuera de él apunta al backend local.
    const isServedFromApi = window.location.protocol.startsWith('http') && window.location.port === '8081';
    const DEFAULT_API_URL = isServedFromApi ? '/api/productos' : 'http://localhost:8081/api/productos';
    const LEGACY_API_URL = 'http://localhost:8080/api/productos';
    // Conserva una URL configurada por el usuario; reemplaza la ruta antigua por defecto.
    const storedApiUrl = localStorage.getItem('api_productos_url');
    const initialApiUrl = !storedApiUrl || storedApiUrl === LEGACY_API_URL
        ? DEFAULT_API_URL
        : storedApiUrl;

    if (storedApiUrl === LEGACY_API_URL) {
        localStorage.setItem('api_productos_url', initialApiUrl);
    }

    // Estado de paginación, datos visibles y elementos actualmente abiertos.
    const state = {
        apiUrl: initialApiUrl,
        currentPage: 0,
        pageSize: 10,
        totalElements: 0,
        totalPages: 0,
        isFirst: true,
        isLast: false,
        products: [],
        filteredProducts: [],
        productToDelete: null,
        editingProductId: null,
        isInspectorCollapsed: false
    };

    // Referencias cacheadas a los elementos HTML que el script lee o actualiza.
    const elements = {
        // Navbar & Config
        apiStatusBadge: document.getElementById('apiStatusBadge'),
        apiStatusText: document.getElementById('apiStatusText'),
        apiUrlInput: document.getElementById('apiUrlInput'),
        btnUpdateApiUrl: document.getElementById('btnUpdateApiUrl'),

        // Métricas
        statTotalElements: document.getElementById('statTotalElements'),
        statCurrentPage: document.getElementById('statCurrentPage'),
        statTotalPages: document.getElementById('statTotalPages'),
        statDisplayedElements: document.getElementById('statDisplayedElements'),

        // Toolbar
        pageSizeSelect: document.getElementById('pageSizeSelect'),
        searchInput: document.getElementById('searchInput'),
        btnCreateProduct: document.getElementById('btnCreateProduct'),
        btnRefresh: document.getElementById('btnRefresh'),
        quickDeleteIdInput: document.getElementById('quickDeleteIdInput'),
        btnQuickDelete: document.getElementById('btnQuickDelete'),

        // Tabla & Estados
        productsTable: document.getElementById('productsTable'),
        productsTableBody: document.getElementById('productsTableBody'),
        loadingState: document.getElementById('loadingState'),
        emptyState: document.getElementById('emptyState'),
        paginationFooter: document.getElementById('paginationFooter'),
        paginationInfo: document.getElementById('paginationInfo'),
        paginationButtons: document.getElementById('paginationButtons'),

        // Inspector HTTP
        inspectorHeader: document.getElementById('inspectorHeader'),
        inspectorBody: document.getElementById('inspectorBody'),
        responseStatusBadge: document.getElementById('responseStatusBadge'),
        responseTime: document.getElementById('responseTime'),
        jsonResponseDisplay: document.getElementById('jsonResponseDisplay'),
        btnToggleInspector: document.getElementById('btnToggleInspector'),

        // Modal de creación y edición
        productModal: document.getElementById('productModal'),
        productForm: document.getElementById('productForm'),
        productModalTitle: document.getElementById('productModalTitle'),
        productName: document.getElementById('productName'),
        productDescription: document.getElementById('productDescription'),
        productPrice: document.getElementById('productPrice'),
        productQuantity: document.getElementById('productQuantity'),
        productState: document.getElementById('productState'),
        btnCancelProduct: document.getElementById('btnCancelProduct'),
        btnSaveProduct: document.getElementById('btnSaveProduct'),

        // Modal de Eliminación
        deleteModal: document.getElementById('deleteModal'),
        deleteProductName: document.getElementById('deleteProductName'),
        deleteProductId: document.getElementById('deleteProductId'),
        deleteProductPrice: document.getElementById('deleteProductPrice'),
        btnCancelDelete: document.getElementById('btnCancelDelete'),
        btnConfirmDelete: document.getElementById('btnConfirmDelete'),

        // Toasts
        toastContainer: document.getElementById('toastContainer')
    };

    // ===================================================================
    // INICIALIZACIÓN
    // ===================================================================
    /** Prepara la URL, conecta eventos de usuario y solicita la página inicial. */
    function init() {
        elements.apiUrlInput.value = state.apiUrl;
        setupEventListeners();
        cargarProductos(state.currentPage, state.pageSize);
    }

    // ===================================================================
    // CONFIGURACIÓN DE EVENT LISTENERS
    // ===================================================================
    /** Registra una sola vez las acciones de controles, formularios y modales. */
    function setupEventListeners() {
        // Cambiar la API permite apuntar el panel a otra instancia y recordar esa elección.
        elements.btnUpdateApiUrl.addEventListener('click', () => {
            const newUrl = elements.apiUrlInput.value.trim();
            if (newUrl) {
                state.apiUrl = newUrl;
                localStorage.setItem('api_productos_url', newUrl);
                showToast('success', 'URL Actualizada', `Nueva URL configurada: ${newUrl}`);
                cargarProductos(0, state.pageSize);
            }
        });

        // Al cambiar el tamaño se vuelve a la primera página para evitar un índice inválido.
        elements.pageSizeSelect.addEventListener('change', (e) => {
            state.pageSize = parseInt(e.target.value, 10);
            state.currentPage = 0; // Reiniciar a la primera página
            cargarProductos(state.currentPage, state.pageSize);
        });

        elements.btnCreateProduct.addEventListener('click', () => abrirFormularioProducto());
        elements.productForm.addEventListener('submit', guardarProducto);
        elements.btnCancelProduct.addEventListener('click', cerrarFormularioProducto);
        elements.productModal.addEventListener('click', (e) => {
            if (e.target === elements.productModal) {
                cerrarFormularioProducto();
            }
        });

        // Recarga los datos actuales y anima el icono mientras se procesa la consulta.
        elements.btnRefresh.addEventListener('click', () => {
            animateRefreshButton(true);
            cargarProductos(state.currentPage, state.pageSize);
        });

        // Filtra en memoria la página descargada; no emite una consulta por cada tecla.
        elements.searchInput.addEventListener('input', (e) => {
            const query = e.target.value.toLowerCase().trim();
            filtrarProductosEnMemoria(query);
        });

        // Permite solicitar el borrado directo; la confirmación evita eliminar accidentalmente.
        elements.btnQuickDelete.addEventListener('click', () => {
            const idVal = parseInt(elements.quickDeleteIdInput.value, 10);
            if (isNaN(idVal) || idVal <= 0) {
                showToast('warning', 'ID Inválido', 'Por favor ingresa un número de ID mayor a 0.');
                return;
            }
            abrirModalEliminar({ id: idVal, nombre: 'Producto #' + idVal, precio: 0 });
        });

        // Los botones del modal cierran el diálogo o ejecutan la eliminación confirmada.
        elements.btnCancelDelete.addEventListener('click', cerrarModalEliminar);
        elements.btnConfirmDelete.addEventListener('click', confirmarEliminacion);

        // Solo cierra si se pulsa el fondo; un clic dentro del diálogo no lo descarta.
        elements.deleteModal.addEventListener('click', (e) => {
            if (e.target === elements.deleteModal) {
                cerrarModalEliminar();
            }
        });

        // Escape cierra cualquier diálogo que esté abierto.
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && elements.deleteModal.style.display !== 'none') {
                cerrarModalEliminar();
            }
            if (e.key === 'Escape' && elements.productModal.style.display !== 'none') {
                cerrarFormularioProducto();
            }
        });

        // El encabezado del inspector alterna la visibilidad del JSON de respuesta.
        elements.inspectorHeader.addEventListener('click', toggleInspector);
    }

    // ===================================================================
    // LLAMADAS AL CONTROLADOR REST
    // ===================================================================

    /**
     * Descarga una página desde el backend, actualiza el estado de conexión y renderiza
     * tabla, métricas e información de paginación.
     */
    async function cargarProductos(page = 0, size = 10) {
        mostrarCargando(true);
        const url = `${state.apiUrl}?page=${page}&size=${size}`;

        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'GET',
                headers: { 'Accept': 'application/json' }
            });
            const duracion = Math.round(performance.now() - inicio);

            let data;
            try {
                data = await response.json();
            } catch (err) {
                data = { status: response.status, message: 'Respuesta no parseable como JSON' };
            }

            actualizarEstadoConexion(true, `Conectado (${response.status})`);
            actualizarInspector(response.status, data, duracion);

            if (response.ok && data.data) {
                const pageData = data.data;
                state.currentPage = pageData.page;
                state.pageSize = pageData.size;
                state.totalElements = pageData.totalElements;
                state.totalPages = pageData.totalPages;
                state.isFirst = pageData.first;
                state.isLast = pageData.last;
                state.products = pageData.content || [];
                state.filteredProducts = [...state.products];

                // Mantiene el filtro activo al recargar; si está vacío, muestra toda la página.
                if (elements.searchInput.value.trim() !== '') {
                    filtrarProductosEnMemoria(elements.searchInput.value.trim().toLowerCase());
                } else {
                    renderizarTabla(state.filteredProducts);
                }

                actualizarMetricas();
                renderizarPaginacion();
            } else {
                // Una respuesta HTTP de error muestra el mensaje del backend y limpia la tabla.
                actualizarEstadoConexion(false, `Error HTTP ${response.status}`);
                showToast('error', `Error ${data.status || response.status}`, data.message || 'Error al consultar productos.');
                state.products = [];
                state.filteredProducts = [];
                renderizarTabla([]);
            }
        } catch (error) {
            console.error('Error al conectar con la API:', error);
            actualizarEstadoConexion(false, 'Servidor no disponible');
            actualizarInspector(0, { error: error.message, detalle: 'No se pudo conectar con el microservicio en ' + url }, 0);
            showToast('error', 'Error de Conexión', 'No se pudo comunicar con el servidor en ' + state.apiUrl + '. ¿Está corriendo Spring Boot?');
            state.products = [];
            state.filteredProducts = [];
            renderizarTabla([]);
            actualizarMetricas();
        } finally {
            mostrarCargando(false);
            animateRefreshButton(false);
        }
    }

    /** Envía DELETE para un producto y actualiza la lista solo tras respuesta exitosa. */
    async function eliminarProducto(id) {
        const url = `${state.apiUrl}/${id}`;

        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method: 'DELETE',
                headers: { 'Accept': 'application/json' }
            });
            const duracion = Math.round(performance.now() - inicio);

            let data;
            try {
                data = await response.json();
            } catch (err) {
                data = { status: response.status, message: 'Respuesta no parseable como JSON' };
            }

            actualizarInspector(response.status, data, duracion);

            if (response.ok) {
                showToast('success', 'Producto Eliminado', data.message || `Producto con ID ${id} eliminado.`);
                
                // Evita quedar en una página vacía si se eliminó su único registro.
                if (state.products.length === 1 && state.currentPage > 0) {
                    state.currentPage -= 1;
                }
                // Sincroniza la tabla con la base luego del borrado.
                cargarProductos(state.currentPage, state.pageSize);
            } else {
                // Presenta el mensaje de validación devuelto por la API.
                showToast('error', `Error al Eliminar (${data.status || response.status})`, data.message || 'No fue posible eliminar el producto.');
            }
        } catch (error) {
            console.error('Error al intentar eliminar producto:', error);
            actualizarInspector(0, { error: error.message, url }, 0);
            showToast('error', 'Fallo de Red', 'Error al procesar la solicitud de eliminación.');
        }
    }

    /**
     * Serializa el formulario y usa POST al crear o PUT al editar; después de guardar,
     * cierra el modal y vuelve a consultar los datos actualizados.
     */
    async function guardarProducto(event) {
        event.preventDefault();
        const id = state.editingProductId;
        const method = id === null ? 'POST' : 'PUT';
        const url = id === null ? state.apiUrl : `${state.apiUrl}/${id}`;
        const producto = {
            nombre: elements.productName.value.trim(),
            descripcion: elements.productDescription.value.trim(),
            precio: Number(elements.productPrice.value),
            cantidad: Number(elements.productQuantity.value),
            estado: elements.productState.checked
        };

        elements.btnSaveProduct.disabled = true;
        try {
            const inicio = performance.now();
            const response = await fetch(url, {
                method,
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(producto)
            });
            const duracion = Math.round(performance.now() - inicio);
            const data = await response.json();
            actualizarInspector(response.status, data, duracion);

            if (!response.ok) {
                showToast('error', `Error ${response.status}`, data.message || 'No se pudo guardar el producto.');
                return;
            }

            showToast('success', id === null ? 'Producto creado' : 'Producto actualizado', data.message || 'Cambios guardados.');
            cerrarFormularioProducto();
            if (id === null) {
                state.currentPage = 0;
            }
            await cargarProductos(state.currentPage, state.pageSize);
        } catch (error) {
            console.error('Error al guardar producto:', error);
            actualizarInspector(0, { error: error.message, url }, 0);
            showToast('error', 'Error de conexión', 'No se pudo guardar el producto en el servidor.');
        } finally {
            elements.btnSaveProduct.disabled = false;
        }
    }

    // ===================================================================
    // RENDERIZADO DE LA INTERFAZ
    // ===================================================================

    /** Construye de forma segura las filas y enlaza las acciones de edición y borrado. */
    function renderizarTabla(productos) {
        elements.productsTableBody.innerHTML = '';

        if (!productos || productos.length === 0) {
            elements.productsTable.style.display = 'none';
            elements.emptyState.style.display = 'flex';
            elements.statDisplayedElements.textContent = '0';
            return;
        }

        elements.productsTable.style.display = 'table';
        elements.emptyState.style.display = 'none';
        elements.statDisplayedElements.textContent = productos.length;

        productos.forEach(prod => {
            const tr = document.createElement('tr');

            // Las etiquetas del producto se escapan antes de insertarse como HTML.
            const estadoBadge = prod.estado
                ? `<span class="badge-state active">● Activo</span>`
                : `<span class="badge-state inactive">○ Inactivo</span>`;

            tr.innerHTML = `
                <td><span class="product-id-badge">#${prod.id}</span></td>
                <td>
                    <span class="product-title">${escapeHtml(prod.nombre)}</span>
                </td>
                <td>
                    <span class="product-desc" title="${escapeHtml(prod.descripcion || 'Sin descripción')}">
                        ${escapeHtml(prod.descripcion || '—')}
                    </span>
                </td>
                <td>
                    <span class="price-text">${formatearPrecio(prod.precio)}</span>
                </td>
                <td>
                    <span class="stock-pill">${prod.cantidad} unid.</span>
                </td>
                <td>${estadoBadge}</td>
                <td>
                    <div class="product-row-actions">
                    <button class="btn-edit-row" type="button" title="Editar producto">
                        Editar
                    </button>
                    <button class="btn-delete-row" data-id="${prod.id}" title="Eliminar Producto">
                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <polyline points="3 6 5 6 21 6"></polyline>
                            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                        </svg>
                        <span>Eliminar</span>
                    </button>
                    </div>
                </td>
            `;

            tr.querySelector('.btn-edit-row').addEventListener('click', () => editarProducto(prod));
            const btnDelete = tr.querySelector('.btn-delete-row');
            btnDelete.addEventListener('click', () => {
                abrirModalEliminar(prod);
            });

            elements.productsTableBody.appendChild(tr);
        });
    }

    /** Calcula la ventana de páginas y crea botones para ir al principio, atrás o adelante. */
    function renderizarPaginacion() {
        elements.paginationButtons.innerHTML = '';

        if (state.totalPages <= 0) {
            elements.paginationInfo.textContent = 'Sin registros disponibles';
            return;
        }

        // Info textual
        const inicio = (state.currentPage * state.pageSize) + 1;
        const fin = Math.min((state.currentPage + 1) * state.pageSize, state.totalElements);
        elements.paginationInfo.textContent = `Mostrando ${inicio} a ${fin} de ${state.totalElements} productos (Pág. ${state.currentPage + 1} de ${state.totalPages})`;

        // Botón Primera Página («)
        const btnFirst = crearBotonPaginacion('«', 0, state.isFirst, 'Primera Página');
        elements.paginationButtons.appendChild(btnFirst);

        // Botón Anterior (‹)
        const btnPrev = crearBotonPaginacion('‹ Ant', state.currentPage - 1, state.isFirst, 'Página Anterior');
        elements.paginationButtons.appendChild(btnPrev);

        // Limita el número de botones visibles para que la paginación no crezca sin límite.
        const maxBotones = 5;
        let startPage = Math.max(0, state.currentPage - Math.floor(maxBotones / 2));
        let endPage = Math.min(state.totalPages - 1, startPage + maxBotones - 1);

        if (endPage - startPage + 1 < maxBotones) {
            startPage = Math.max(0, endPage - maxBotones + 1);
        }

        for (let i = startPage; i <= endPage; i++) {
            const btnPage = crearBotonPaginacion((i + 1).toString(), i, false);
            if (i === state.currentPage) {
                btnPage.classList.add('active');
            }
            elements.paginationButtons.appendChild(btnPage);
        }

        // Botón Siguiente (›)
        const btnNext = crearBotonPaginacion('Sig ›', state.currentPage + 1, state.isLast, 'Página Siguiente');
        elements.paginationButtons.appendChild(btnNext);

        // Botón Última Página (»)
        const btnLast = crearBotonPaginacion('»', state.totalPages - 1, state.isLast, 'Última Página');
        elements.paginationButtons.appendChild(btnLast);
    }

    /** Crea un control de página y lo desactiva cuando el destino no está disponible. */
    function crearBotonPaginacion(texto, targetPage, disabled = false, title = '') {
        const btn = document.createElement('button');
        btn.className = 'page-btn';
        btn.textContent = texto;
        if (title) btn.title = title;
        if (disabled) {
            btn.disabled = true;
        } else {
            btn.addEventListener('click', () => {
                if (targetPage !== state.currentPage && targetPage >= 0 && targetPage < state.totalPages) {
                    state.currentPage = targetPage;
                    cargarProductos(state.currentPage, state.pageSize);
                }
            });
        }
        return btn;
    }

    /** Refleja los totales y la página actual en las tarjetas de resumen. */
    function actualizarMetricas() {
        elements.statTotalElements.textContent = state.totalElements;
        elements.statCurrentPage.textContent = state.totalPages > 0 ? (state.currentPage + 1) : 0;
        elements.statTotalPages.textContent = state.totalPages;
        elements.statDisplayedElements.textContent = state.filteredProducts.length;
    }

    /** Aplica el término de búsqueda a nombre, descripción e ID de los productos cargados. */
    function filtrarProductosEnMemoria(termino) {
        if (!termino) {
            state.filteredProducts = [...state.products];
        } else {
            state.filteredProducts = state.products.filter(p => {
                const nombre = (p.nombre || '').toLowerCase();
                const desc = (p.descripcion || '').toLowerCase();
                const id = p.id.toString();
                return nombre.includes(termino) || desc.includes(termino) || id.includes(termino);
            });
        }
        renderizarTabla(state.filteredProducts);
    }

    // ===================================================================
    // MODAL DE CONFIRMACIÓN
    // ===================================================================
    /** Guarda el producto elegido y completa el diálogo con sus datos antes de mostrarlo. */
    function abrirModalEliminar(producto) {
        state.productToDelete = producto;
        elements.deleteProductName.textContent = producto.nombre || 'Producto sin nombre';
        elements.deleteProductId.textContent = '#' + producto.id;
        elements.deleteProductPrice.textContent = formatearPrecio(producto.precio || 0);
        elements.deleteModal.style.display = 'flex';
    }

    /** Oculta el diálogo de borrado y elimina la selección guardada. */
    function cerrarModalEliminar() {
        elements.deleteModal.style.display = 'none';
        state.productToDelete = null;
    }

    /** Reutiliza el formulario para alta o edición, rellenándolo cuando recibe un producto. */
    function abrirFormularioProducto(producto = null) {
        state.editingProductId = producto ? producto.id : null;
        elements.productModalTitle.textContent = producto ? 'Editar producto' : 'Nuevo producto';
        elements.btnSaveProduct.textContent = producto ? 'Guardar cambios' : 'Crear producto';
        elements.productName.value = producto ? producto.nombre : '';
        elements.productDescription.value = producto ? (producto.descripcion || '') : '';
        elements.productPrice.value = producto ? producto.precio : '';
        elements.productQuantity.value = producto ? producto.cantidad : '';
        elements.productState.checked = producto ? Boolean(producto.estado) : true;
        elements.productModal.style.display = 'flex';
        elements.productName.focus();
    }

    /** Abre el formulario con los valores actuales de la fila seleccionada. */
    function editarProducto(producto) {
        abrirFormularioProducto(producto);
    }

    /** Cierra y restablece el formulario para que el próximo alta empiece vacío. */
    function cerrarFormularioProducto() {
        elements.productModal.style.display = 'none';
        elements.productForm.reset();
        state.editingProductId = null;
    }

    /** Ejecuta DELETE únicamente después de que el usuario confirme el modal. */
    function confirmarEliminacion() {
        if (state.productToDelete) {
            const id = state.productToDelete.id;
            cerrarModalEliminar();
            eliminarProducto(id);
        }
    }

    // ===================================================================
    // CONSOLA / INSPECTOR DE RESPUESTAS HTTP
    // ===================================================================
    /** Muestra el código HTTP, duración y cuerpo JSON de la última petición. */
    function actualizarInspector(status, data, duracionMs = 0) {
        const now = new Date().toLocaleTimeString();
        elements.responseTime.textContent = `Hora: ${now} (${duracionMs}ms)`;

        elements.responseStatusBadge.className = 'badge';
        if (status >= 200 && status < 300) {
            elements.responseStatusBadge.classList.add('badge-success');
            elements.responseStatusBadge.textContent = `Status: ${status} OK`;
        } else if (status === 400) {
            elements.responseStatusBadge.classList.add('badge-warning');
            elements.responseStatusBadge.textContent = `Status: 400 Bad Request`;
        } else if (status >= 500) {
            elements.responseStatusBadge.classList.add('badge-danger');
            elements.responseStatusBadge.textContent = `Status: ${status} Error`;
        } else {
            elements.responseStatusBadge.classList.add('badge-neutral');
            elements.responseStatusBadge.textContent = status ? `Status: ${status}` : 'Sin Conexión';
        }

        elements.jsonResponseDisplay.textContent = JSON.stringify(data, null, 2);
    }

    /** Alterna entre el inspector JSON expandido y contraído. */
    function toggleInspector() {
        state.isInspectorCollapsed = !state.isInspectorCollapsed;
        if (state.isInspectorCollapsed) {
            elements.inspectorBody.classList.add('collapsed');
            elements.btnToggleInspector.style.transform = 'rotate(180deg)';
        } else {
            elements.inspectorBody.classList.remove('collapsed');
            elements.btnToggleInspector.style.transform = 'rotate(0deg)';
        }
    }

    // ===================================================================
    // UTILIDADES
    // ===================================================================
    /** Cambia el indicador visual y el texto de conexión con la API. */
    function actualizarEstadoConexion(online, texto) {
        elements.apiStatusBadge.className = 'api-status-badge ' + (online ? 'online' : 'offline');
        elements.apiStatusText.textContent = texto;
    }

    /** Muestra el spinner y oculta resultados mientras espera la respuesta de red. */
    function mostrarCargando(cargando) {
        if (cargando) {
            elements.loadingState.style.display = 'flex';
            elements.productsTable.style.display = 'none';
            elements.emptyState.style.display = 'none';
        } else {
            elements.loadingState.style.display = 'none';
        }
    }

    /** Añade o quita la animación del icono de recarga. */
    function animateRefreshButton(animating) {
        const icon = elements.btnRefresh.querySelector('.spin-icon');
        if (icon) {
            if (animating) icon.classList.add('spinning');
            else icon.classList.remove('spinning');
        }
    }

    /** Formatea valores numéricos como moneda para mostrarlos en la tabla. */
    function formatearPrecio(valor) {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD',
            minimumFractionDigits: 2
        }).format(valor || 0);
    }

    /** Codifica caracteres HTML especiales para evitar interpretar datos como marcado. */
    function escapeHtml(texto) {
        if (!texto) return '';
        const map = {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#039;'
        };
        return texto.toString().replace(/[&<>"']/g, m => map[m]);
    }

    /** Crea una notificación temporal de éxito, advertencia o error. */
    function showToast(tipo, titulo, mensaje) {
        const toast = document.createElement('div');
        toast.className = `toast ${tipo}`;

        const iconSvg = tipo === 'success' 
            ? `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#10b981" stroke-width="2"><polyline points="20 6 9 17 4 12"></polyline></svg>`
            : tipo === 'warning'
            ? `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#f59e0b" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>`
            : `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="2"><circle cx="12" cy="12" r="10"></circle><line x1="15" y1="9" x2="9" y2="15"></line><line x1="9" y1="9" x2="15" y2="15"></line></svg>`;

        toast.innerHTML = `
            <div class="toast-icon">${iconSvg}</div>
            <div class="toast-content">
                <span class="toast-title">${escapeHtml(titulo)}</span>
                <span class="toast-message">${escapeHtml(mensaje)}</span>
            </div>
        `;

        elements.toastContainer.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(100%)';
            setTimeout(() => toast.remove(), 300);
        }, 4000);
    }

    // Espera a que exista el HTML antes de buscar elementos y conectar los eventos.
    document.addEventListener('DOMContentLoaded', init);
})();
