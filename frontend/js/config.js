
/* ============================================================
   Skin Cancer Detector — site configuration
   ============================================================ */

window.DERMA_CONFIG = {
  // Deployed Java Spring Boot backend on Render
  API_BASE: "https://skin-cancer-java-backend.onrender.com",

  SUPABASE_URL: "https://gaixrfxdfqhqgwkmoimw.supabase.co",

  SUPABASE_ANON_KEY: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJIUzI1NiIsInRvbGUiOiJhbm9uIiwicmVmIjoiZ2FpeHJmeGRmcWhxZ3drbW9pbXciLCJyb2xlIjoiYW5vbiIsImlhdCI6MTc5ODM2NzI2NCwiZXhwIjoyMTEzOTQzMjY0fQ.KhfIvqGzYwnG2tkhF8TOrGT6FSHjm2OeX1rk1Wi4TkY",

  CLASS_LABELS: [
    "Actinic Keratosis",
    "Basal Cell Carcinoma",
    "Dermatofibroma",
    "Melanoma",
    "Nevus",
    "Pigmented Benign Keratosis",
    "Seborrheic Keratosis",
    "Squamous Cell Carcinoma",
    "Vascular Lesion"
  ]
};
