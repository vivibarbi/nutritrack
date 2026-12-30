let graficoPeso = null;

function obtenerCsrf() {
    const token = document.querySelector('meta[name="_csrf"]');
    const header = document.querySelector('meta[name="_csrf_header"]');

    if (!token || !header) {
        throw new Error("No se encontró el token de seguridad.");
    }

    return {
        token: token.content,
        headerName: header.content
    };
}

function mostrarFecha() {
    document.getElementById("fechaActual").textContent =
        new Date().toLocaleDateString("es", {
            year: "numeric",
            month: "long",
            day: "numeric"
        });
}

function obtenerFechaLocal() {
    const ahora = new Date();

    return [
        ahora.getFullYear(),
        String(ahora.getMonth() + 1).padStart(2, "0"),
        String(ahora.getDate()).padStart(2, "0")
    ].join("-");
}

async function cargarRegistros() {
    const respuesta = await fetch("/api/progreso", {
        method: "GET",
        credentials: "same-origin",
        headers: { "Accept": "application/json" }
    });

    if (!respuesta.ok) {
        throw new Error("No se pudo consultar el historial de peso.");
    }

    const registros = await respuesta.json();

    const registroHoy = registros.some(registro =>
        registro.date === obtenerFechaLocal()
    );

    document.getElementById("formularioPeso").hidden = registroHoy;
    document.getElementById("pesoRegistradoHoy").hidden = !registroHoy;

    mostrarHistorial(registros);
    mostrarGrafico(registros);
}

function mostrarHistorial(registros) {
    const tabla = document.getElementById("historialPeso");
    tabla.replaceChildren();

    if (registros.length === 0) {
        const fila = document.createElement("tr");
        const celda = document.createElement("td");

        celda.colSpan = 2;
        celda.textContent = "No tienes registros todavía.";

        fila.appendChild(celda);
        tabla.appendChild(fila);
        return;
    }

    const ordenados = [...registros].sort((a, b) =>
        b.date.localeCompare(a.date)
    );

    ordenados.forEach(registro => {
        const fila = document.createElement("tr");

        const fecha = document.createElement("td");
        fecha.textContent = registro.date;

        const peso = document.createElement("td");
        peso.textContent = Number(registro.weight).toFixed(2) + " kg";

        fila.appendChild(fecha);
        fila.appendChild(peso);
        tabla.appendChild(fila);
    });
}

function mostrarGrafico(registros) {
    const canvas = document.getElementById("graficoPeso");
    const mensaje = document.getElementById("mensajeGrafico");

    if (graficoPeso) {
        graficoPeso.destroy();
        graficoPeso = null;
    }

    if (registros.length === 0) {
        mensaje.textContent = "Todavía no tienes registros para mostrar.";
        return;
    }

    mensaje.textContent = "";

    const ordenados = [...registros].sort((a, b) =>
        a.date.localeCompare(b.date)
    );

    graficoPeso = new Chart(canvas, {
        type: "line",
        data: {
            labels: ordenados.map(r => r.date),
            datasets: [{
                label: "Mi peso (kg)",
                data: ordenados.map(r => Number(r.weight)),
                borderColor: "#e50914",
                backgroundColor: "rgba(229, 9, 20, 0.15)",
                borderWidth: 3,
                fill: true,
                tension: 0.3,
                pointRadius: 5,
                pointBackgroundColor: "#e50914",
                pointBorderColor: "#ffffff",
                pointBorderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    labels: { color: "#ffffff" }
                }
            },
            scales: {
                y: {
                    beginAtZero: false,
                    title: {
                        display: true,
                        text: "Peso (kg)",
                        color: "#ffffff"
                    },
                    ticks: { color: "#aaaaaa" },
                    grid: { color: "#303030" }
                },
                x: {
                    title: {
                        display: true,
                        text: "Fecha",
                        color: "#ffffff"
                    },
                    ticks: { color: "#aaaaaa" },
                    grid: { color: "#303030" }
                }
            }
        }
    });
}

function configurarFormulario() {
    const formulario = document.getElementById("formularioPeso");
    const boton = document.getElementById("btnRegistrarPeso");
    const mensaje = document.getElementById("mensajePeso");

    formulario.addEventListener("submit", async function (e) {
        e.preventDefault();

        const peso = Number(document.getElementById("peso").value);

        if (!Number.isFinite(peso) || peso <= 0 || peso > 1000) {
            mensaje.textContent = "Introduce un peso válido.";
            mensaje.className = "peso-mensaje text-danger";
            return;
        }

        boton.disabled = true;
        mensaje.textContent = "Guardando registro...";
        mensaje.className = "peso-mensaje";

        try {
            const csrf = obtenerCsrf();

            const respuesta = await fetch("/api/progreso", {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json",
                    [csrf.headerName]: csrf.token
                },
                body: JSON.stringify({
                    peso: peso
                })
            });

            const resultado = await respuesta.json();

            if (!respuesta.ok) {
                throw new Error(
                    resultado.error || "No se pudo guardar el peso."
                );
            }

            mensaje.textContent = "¡Peso registrado correctamente!";
            mensaje.className = "peso-mensaje text-success";

            formulario.reset();

            await cargarRegistros();

        } catch (error) {
            console.error(error);
            mensaje.textContent = error.message;
            mensaje.className = "peso-mensaje text-danger";

        } finally {
            boton.disabled = false;
        }
    });
}

document.addEventListener("DOMContentLoaded", async () => {
    mostrarFecha();
    configurarFormulario();

    try {
        await cargarRegistros();
    } catch (error) {
        console.error(error);

        document.getElementById("mensajePeso").textContent =
            "No se pudo cargar el historial. Actualiza la página.";
    }
});
