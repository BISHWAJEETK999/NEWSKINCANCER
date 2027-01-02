
/* ============================================================
   Skin Cancer Detector — site configuration
   ============================================================ */

window.DERMA_CONFIG = {
  // Deployed Java Spring Boot backend on Render
  API_BASE: "https://skin-cancer-java-backend.onrender.com",

  // Supabase cloud configuration
  SUPABASE_URL: "https://gaixrfxdfqhqgwkmoimw.supabase.co",

  SUPABASE_ANON_KEY: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.KhfIvqGzYwnG2tkhF8TOrGT6FSHjm2OeX1rk1Wi4TkY",

  // Nine skin-lesion classification labels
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
