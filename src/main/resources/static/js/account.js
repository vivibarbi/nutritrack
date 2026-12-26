document.addEventListener("DOMContentLoaded", function () {

    const form = document.getElementById("nutritionForm");

    if (!form) return;

    const editBtn = document.getElementById("editProfileBtn");
    const saveBtn = document.getElementById("saveProfileBtn");
    const cancelBtn = document.getElementById("cancelProfileBtn");

    const fields = form.querySelectorAll("input, select");

    let originalValues = [];

    editBtn.addEventListener("click", function () {

        originalValues = Array.from(fields).map(field => field.value);

        fields.forEach(field => field.disabled = false);

        editBtn.style.display = "none";
        saveBtn.style.display = "inline-flex";
        cancelBtn.style.display = "inline-flex";
    });

    cancelBtn.addEventListener("click", function () {

        fields.forEach((field, index) => {
            field.value = originalValues[index];
            field.disabled = true;
        });

        editBtn.style.display = "inline-flex";
        saveBtn.style.display = "none";
        cancelBtn.style.display = "none";
    });

});