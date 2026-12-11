export const modules = [
  {
    "name": "Patient",
    "path": "patients",
    "fields": [
      {
        "name": "name",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "email",
        "type": "email",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "phone",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "bloodGroup",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      }
    ]
  },
  {
    "name": "Doctor",
    "path": "doctors",
    "fields": [
      {
        "name": "name",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "specialty",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "email",
        "type": "email",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "phone",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      }
    ]
  },
  {
    "name": "Appointment",
    "path": "appointments",
    "fields": [
      {
        "name": "patientId",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "doctorId",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "scheduledAt",
        "type": "datetime-local",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "status",
        "type": "text",
        "numeric": false,
        "options": [
          "SCHEDULED",
          "COMPLETED",
          "CANCELLED"
        ],
        "required": true
      },
      {
        "name": "reason",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      }
    ]
  },
  {
    "name": "Medicine",
    "path": "medicines",
    "fields": [
      {
        "name": "name",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "batch",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "quantity",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "expiryDate",
        "type": "date",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "unitPrice",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      }
    ]
  },
  {
    "name": "Invoice",
    "path": "invoices",
    "fields": [
      {
        "name": "patientId",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "description",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "amount",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "status",
        "type": "text",
        "numeric": false,
        "options": [
          "UNPAID",
          "PAID",
          "VOID"
        ],
        "required": true
      }
    ]
  },
  {
    "name": "LabOrder",
    "path": "lab-orders",
    "fields": [
      {
        "name": "patientId",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "testName",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "status",
        "type": "text",
        "numeric": false,
        "options": [
          "PENDING",
          "COMPLETED"
        ],
        "required": true
      },
      {
        "name": "result",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": false
      }
    ]
  },
  {
    "name": "Bed",
    "path": "beds",
    "fields": [
      {
        "name": "ward",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "bedNumber",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "status",
        "type": "text",
        "numeric": false,
        "options": [
          "AVAILABLE",
          "OCCUPIED",
          "MAINTENANCE"
        ],
        "required": true
      }
    ]
  },
  {
    "name": "Prescription",
    "path": "prescriptions",
    "fields": [
      {
        "name": "patientId",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "doctorId",
        "type": "number",
        "numeric": true,
        "options": null,
        "required": true
      },
      {
        "name": "medication",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "dosage",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "frequency",
        "type": "text",
        "numeric": false,
        "options": null,
        "required": true
      },
      {
        "name": "status",
        "type": "text",
        "numeric": false,
        "options": [
          "ACTIVE",
          "COMPLETED",
          "CANCELLED"
        ],
        "required": true
      }
    ]
  }
];
