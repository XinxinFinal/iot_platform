# IoT Platform Frontend

> IoT Platform Management Console - Vue 3 + Element Plus + ECharts

## Tech Stack

- **Vue 3** - Progressive JavaScript Framework
- **Vite** - Next Generation Frontend Tooling
- **Element Plus** - Vue 3 UI Library
- **ECharts** - Visualization Library
- **Pinia** - State Management
- **Vue Router** - SPA Routing
- **Axios** - HTTP Client

## Project Structure

```
iot-platform-web/
├── public/
│   └── favicon.svg
├── src/
│   ├── api/                    # API modules
│   │   ├── request.js          # Axios instance & interceptors
│   │   ├── auth.js             # Auth, User, Menu APIs
│   │   ├── device.js           # Device, Product, Group APIs
│   │   ├── data.js             # Data collection APIs
│   │   ├── rule.js             # Rule engine APIs
│   │   └── notification.js    # Notification APIs
│   ├── components/
│   │   ├── layout/             # Layout components
│   │   │   ├── MainLayout.vue
│   │   │   ├── Sidebar.vue
│   │   │   └── Header.vue
│   │   ├── chart/              # Chart components
│   │   │   └── DataChart.vue
│   │   └── common/             # Common components
│   │       └── StatusBadge.vue
│   ├── views/                  # Page components
│   │   ├── login/             # Login page
│   │   ├── dashboard/          # Dashboard
│   │   ├── device/            # Device management
│   │   ├── product/            # Product management
│   │   ├── data/               # Data query
│   │   ├── rule/               # Rule engine
│   │   ├── notification/       # Notifications
│   │   ├── virtual-device/    # Virtual devices
│   │   └── error/              # Error pages
│   ├── router/                 # Router configuration
│   ├── stores/                 # Pinia stores
│   │   ├── user.js            # User store
│   │   └── app.js             # App store
│   ├── styles/                 # Global styles
│   │   ├── variables.scss      # CSS variables
│   │   └── global.scss        # Global styles
│   ├── utils/                  # Utilities
│   └── App.vue                 # Root component
├── index.html
├── vite.config.js
└── package.json
```

## Development

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## Features

- **Dashboard** - Device statistics, trends, alerts
- **Device Management** - List, detail, status monitoring
- **Product Management** - Product CRUD, thing model configuration
- **Device Groups** - Hierarchical group management
- **Data Query** - Historical data with charts
- **Rule Engine** - Rule creation, enable/disable
- **Notifications** - Alert management
- **Virtual Devices** - Device simulation control

## API Configuration

The frontend connects to API Gateway at `http://localhost:8089/api/v1`

Configure proxy in `vite.config.js`:

```js
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8089',
      changeOrigin: true,
      rewrite: (path) => path.replace(/^\/api/, '')
    }
  }
}
```

## Default Login

- Username: `admin`
- Password: `admin123`

## Pages

| Route | Page | Description |
|-------|------|-------------|
| `/login` | Login | User login |
| `/dashboard` | Dashboard | Overview statistics |
| `/devices` | Device List | Device management |
| `/devices/:id` | Device Detail | Device details |
| `/products` | Product List | Product management |
| `/products/:id/thing-model` | Thing Model | Product model config |
| `/device-groups` | Device Groups | Group tree |
| `/data` | Data Query | Historical data |
| `/rules` | Rule List | Rule management |
| `/rules/create` | Create Rule | Create new rule |
| `/notifications` | Notifications | Alert list |
| `/virtual-devices` | Virtual Devices | Simulation control |