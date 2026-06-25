async function uploadFile() {

    const fileInput = document.getElementById("fileInput");
    const file = fileInput.files[0];

    const status = document.getElementById("status");
    const loader = document.getElementById("loader");

    if (!file) {
        status.innerText = "❌ Please select an XML file";
        status.style.color = "red";
        return;
    }

    // Validate file type
    if (!file.name.endsWith(".xml")) {
        status.innerText = "❌ Only XML files are allowed";
        status.style.color = "red";
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
        loader.style.display = "block";
        status.innerText = "Uploading...";
        status.style.color = "black";

        const response = await fetch("http://localhost:8080/upload", {
            method: "POST",
            body: formData
        });

        const result = await response.text();

        loader.style.display = "none";

        if (response.ok) {
            status.innerText = "✅ " + result;
            status.style.color = "green";
        } else {
            status.innerText = "❌ " + result;
            status.style.color = "red";
        }

    } catch (error) {
        loader.style.display = "none";
        status.innerText = "❌ Upload failed (server not reachable)";
        status.style.color = "red";
        console.error(error);
    }
}