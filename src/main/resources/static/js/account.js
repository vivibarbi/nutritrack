document.addEventListener("DOMContentLoaded", function () {

    const display = document.getElementById("profileDisplay");
    const form = document.getElementById("nutritionForm");

    const editBtn = document.getElementById("editProfileBtn");
    const cancelBtn = document.getElementById("cancelProfileBtn");

    if (!display || !form || !editBtn || !cancelBtn) return;

    editBtn.addEventListener("click", function () {
        display.style.display = "none";
        form.style.display = "block";
    });

    cancelBtn.addEventListener("click", function () {
        form.reset();
        form.style.display = "none";
        display.style.display = "grid";
    });

});
