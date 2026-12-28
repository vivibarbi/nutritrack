document.addEventListener("DOMContentLoaded", function () {

    const form = document.getElementById("fitnessForm");

    if (!form) return;

    const resultados = document.getElementById("resultados");
    const macros = document.getElementById("macros");

    form.addEventListener("submit", function (e) {

        e.preventDefault();

        const peso = Number(document.getElementById("peso").value);
        const altura = Number(document.getElementById("altura").value);
        const edad = Number(document.getElementById("edad").value);
        const sexo = document.getElementById("sexo").value;
        const actividad = document.getElementById("actividad").value;
        const objetivo = document.getElementById("objetivo").value;

        if (
            !Number.isFinite(peso) || peso <= 0 ||
            !Number.isFinite(altura) || altura <= 0 ||
            !Number.isInteger(edad) || edad < 15 || edad > 100
        ) {
            alert("Por favor, introduce datos válidos.");
            return;
        }

        // 1 TASA METABÓLICA BASAL - MIFFLIN-ST JEOR

        let tmb = (10 * peso) + (6.25 * altura) - (5 * edad);

        if (sexo === "M") {
            tmb += 5;
        } else {
            tmb -= 161;
        }

        // 2 FACTOR DE ACTIVIDAD

        const factores = {
            SEDENTARIO: 1.20,
            LIGERO: 1.375,
            MODERADO: 1.55,
            ALTO: 1.725,
            MUY_ALTO: 1.90
        };

        const tdee = tmb * factores[actividad];

        // 3 CALORÍAS SEGÚN OBJETIVO

        const objetivos = {
            PERDER: 0.85,
            MANTENER: 1.00,
            GANAR: 1.10
        };

        const calorias = tdee * objetivos[objetivo];

        // 4 MACRONUTRIENTES

        const proteinas = peso * 1.8;
        const grasas = peso * 0.8;

        const carbohidratos = Math.max(
            0,
            (calorias - (proteinas * 4) - (grasas * 9)) / 4
        );

        // 5 ÍNDICE DE MASA CORPORAL

        const alturaMetros = altura / 100;
        const imc = peso / (alturaMetros * alturaMetros);

        // 6 MOSTRAR RESULTADOS

        document.getElementById("tmb").textContent =
            Math.round(tmb);

        document.getElementById("tdee").textContent =
            Math.round(tdee);

        document.getElementById("calorias").textContent =
            Math.round(calorias);

        document.getElementById("imc").textContent =
            imc.toFixed(1);

        document.getElementById("proteinas").textContent =
            Math.round(proteinas) + " g";

        document.getElementById("carbohidratos").textContent =
            Math.round(carbohidratos) + " g";

        document.getElementById("grasas").textContent =
            Math.round(grasas) + " g";

        // 7 MOSTRAR SECCIONES

        resultados.classList.remove("hidden");
        macros.classList.remove("hidden");

        resultados.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });

    });

});
