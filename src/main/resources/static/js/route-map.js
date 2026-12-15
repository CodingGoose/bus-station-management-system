(() => {
    // Romania national border polygon (lon, lat) clockwise from NW corner
    const ROMANIA_BORDER = [
        [22.88, 47.96], [23.35, 48.03], [23.89, 47.93], [24.42, 47.95], [24.85, 47.73],
        [25.25, 47.76], [25.60, 47.95], [26.05, 48.02], [26.35, 48.18], [26.70, 48.26],
        [27.05, 48.08], [27.32, 47.82], [27.55, 47.40], [27.80, 47.18], [28.12, 46.85],
        [28.18, 46.50], [28.12, 46.15], [28.15, 45.75], [28.20, 45.47], [28.48, 45.46],
        [28.80, 45.38], [29.25, 45.44], [29.68, 45.22], [29.72, 45.16], [29.62, 44.88],
        [29.15, 44.72], [28.82, 44.45], [28.66, 44.18], [28.64, 43.95], [28.58, 43.74],
        [28.22, 43.82], [27.72, 43.96], [27.27, 44.12], [26.85, 44.08], [26.32, 43.98],
        [25.97, 43.88], [25.35, 43.65], [24.87, 43.72], [24.42, 43.74], [23.95, 43.76],
        [23.40, 43.82], [22.93, 43.99], [22.68, 44.21], [22.58, 44.42], [22.66, 44.63],
        [22.42, 44.72], [22.02, 44.45], [21.65, 44.72], [21.38, 44.82], [21.48, 45.08],
        [21.12, 45.28], [20.85, 45.45], [20.72, 45.78], [20.26, 46.12], [20.72, 46.17],
        [21.18, 46.30], [21.30, 46.55], [21.58, 46.80], [21.78, 47.12], [22.05, 47.42],
        [22.35, 47.65], [22.72, 47.82]
    ];

    // Subtle Carpathian Mountains ridge arc
    const CARPATHIAN_ARC = [
        [24.6, 47.65], [25.3, 47.2], [25.8, 46.6], [26.2, 45.95], [26.0, 45.5],
        [25.3, 45.42], [24.5, 45.48], [23.6, 45.35], [22.8, 45.28], [22.3, 44.95]
    ];

    // Coordinates for major Romanian cities (normalized lowercase, diacritic-free keys)
    const CITY_COORDS = {
        "cluj-napoca": { lat: 46.7712, lon: 23.6236, dx: 0, dy: -15, anchor: "middle" },
        "cluj":        { lat: 46.7712, lon: 23.6236, dx: 0, dy: -15, anchor: "middle" },
        "bucuresti":   { lat: 44.4268, lon: 26.1025, dx: 0, dy: 21, anchor: "middle" },
        "bucharest":   { lat: 44.4268, lon: 26.1025, dx: 0, dy: 21, anchor: "middle" },
        "brasov":      { lat: 45.6579, lon: 25.6012, dx: 12, dy: -4, anchor: "start" },
        "sibiu":       { lat: 45.7983, lon: 24.1256, dx: -8, dy: 18, anchor: "middle" },
        "timisoara":   { lat: 45.7489, lon: 21.2087, dx: 0, dy: 20, anchor: "middle" },
        "iasi":        { lat: 47.1585, lon: 27.6014, dx: 8, dy: -11, anchor: "middle" },
        "oradea":      { lat: 47.0465, lon: 21.9189, dx: -10, dy: -11, anchor: "middle" },
        "constanta":   { lat: 44.1598, lon: 28.6348, dx: -4, dy: 21, anchor: "middle" },
        "targu mures": { lat: 46.5386, lon: 24.5579, dx: 11, dy: -8, anchor: "start" },
        "alba iulia":  { lat: 46.0733, lon: 23.5805, dx: -13, dy: 4, anchor: "end" },
        "arad":        { lat: 46.1866, lon: 21.3123 },
        "craiova":     { lat: 44.3302, lon: 23.7949 },
        "galati":      { lat: 45.4353, lon: 28.0080 },
        "braila":      { lat: 45.2692, lon: 27.9575 },
        "ploiesti":    { lat: 44.9462, lon: 26.0254 },
        "pitesti":     { lat: 44.8565, lon: 24.8692 },
        "bacau":       { lat: 46.5670, lon: 26.9146 },
        "baia mare":   { lat: 47.6567, lon: 23.5850 },
        "satu mare":   { lat: 47.7926, lon: 22.8857 },
        "suceava":     { lat: 47.6635, lon: 26.2732 },
        "botosani":    { lat: 47.7486, lon: 26.6694 },
        "piatra neamt":{ lat: 46.9275, lon: 26.3708 },
        "focsani":     { lat: 45.6967, lon: 27.1833 },
        "buzau":       { lat: 45.1500, lon: 26.8333 },
        "tulcea":      { lat: 45.1716, lon: 28.7914 },
        "drobeta-turnu severin": { lat: 44.6319, lon: 22.6561 },
        "targu jiu":   { lat: 45.0378, lon: 23.2747 },
        "ramnicu valcea": { lat: 45.0997, lon: 24.3693 },
        "deva":        { lat: 45.8833, lon: 22.9000 },
        "hunedoara":   { lat: 45.7500, lon: 22.9000 },
        "resita":      { lat: 45.3008, lon: 21.8892 },
        "zalau":       { lat: 47.1833, lon: 23.0500 },
        "bistrita":    { lat: 47.1333, lon: 24.5000 },
        "miercurea ciuc": { lat: 46.3594, lon: 25.8017 },
        "sfantu gheorghe": { lat: 45.8667, lon: 25.7833 },
        "slatina":     { lat: 44.4333, lon: 24.3667 },
        "alexandria":  { lat: 43.9667, lon: 25.3333 },
        "giurgiu":     { lat: 43.9037, lon: 25.9699 },
        "calarasi":    { lat: 44.2051, lon: 27.3136 },
        "slobozia":    { lat: 44.5639, lon: 27.3661 },
        "targoviste":  { lat: 44.9254, lon: 25.4567 },
        "vaslui":      { lat: 46.6407, lon: 27.7276 },
        "barlad":      { lat: 46.2333, lon: 27.6667 },
        "roman":       { lat: 46.9300, lon: 26.9300 },
        "medias":      { lat: 46.1667, lon: 24.3500 },
        "sighisoara":  { lat: 46.2197, lon: 24.7964 },
        "turda":       { lat: 46.5667, lon: 23.7833 },
        "mangalia":    { lat: 43.8172, lon: 28.5828 }
    };

    const STATUS_STYLE = {
        Active:      { color: "#39ff14", marker: "url(#arrow-active)",      dash: "",    width: 2.8 },
        Planned:     { color: "#ff9900", marker: "url(#arrow-planned)",     dash: "",    width: 2.3 },
        Completed:   { color: "#00d9ff", marker: "url(#arrow-completed)",   dash: "",    width: 2.1 },
        Unscheduled: { color: "#6b806b", marker: "url(#arrow-unscheduled)", dash: "5 4", width: 1.7 }
    };

    // Projection setup
    const LON_MIN = 20.1, LON_MAX = 29.9;
    const LAT_MIN = 43.45, LAT_MAX = 48.42;
    const COS_LAT = Math.cos(45.95 * Math.PI / 180);
    const SVG_W = 760, SVG_H = 410;
    const PAD_X = 72, PAD_Y = 22;

    const geoW = (LON_MAX - LON_MIN) * COS_LAT;
    const geoH = LAT_MAX - LAT_MIN;
    const scale = Math.min((SVG_W - PAD_X * 2) / geoW, (SVG_H - PAD_Y * 2) / geoH);
    const offsetX = (SVG_W - geoW * scale) / 2;
    const offsetY = (SVG_H - geoH * scale) / 2;

    function project(lon, lat) {
        return [
            offsetX + (lon - LON_MIN) * COS_LAT * scale,
            offsetY + (LAT_MAX - lat) * scale
        ];
    }

    function normalizeCity(city) {
        return (city || "")
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .replace(/[șş]/gi, "s")
            .replace(/[țţ]/gi, "t")
            .trim()
            .toLowerCase();
    }

    const SVG_NS = "http://www.w3.org/2000/svg";
    function svgEl(tag, attrs = {}, text) {
        const node = document.createElementNS(SVG_NS, tag);
        for (const [k, v] of Object.entries(attrs)) {
            node.setAttribute(k, v);
        }
        if (text !== undefined) {
            node.textContent = text;
        }
        return node;
    }

    function escapeHtml(str) {
        return String(str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;");
    }

    // Draw static Romania border & Carpathians
    function renderBaseMap() {
        const seaLayer = document.getElementById("sea-layer");
        const mapBase = document.getElementById("map-base");

        const [seaX, seaY] = project(29.45, 44.15);
        seaLayer.appendChild(svgEl("text", {
            x: (seaX + 10).toFixed(1),
            y: (seaY + 14).toFixed(1),
            "font-size": "11",
            "font-style": "italic",
            "font-family": "'Courier New', monospace",
            fill: "#3b6e3b",
            "text-anchor": "middle"
        }, "BLACK SEA"));

        const borderPoints = ROMANIA_BORDER
            .map(([lon, lat]) => project(lon, lat).map(v => v.toFixed(1)).join(","))
            .join(" ");

        mapBase.appendChild(svgEl("polygon", {
            points: borderPoints,
            fill: "#0b220b",
            "fill-opacity": "0.9",
            stroke: "#2d6b2d",
            "stroke-width": "1.8",
            "stroke-linejoin": "round"
        }));

        const carpPath = CARPATHIAN_ARC.map(([lon, lat], i) => {
            const [x, y] = project(lon, lat);
            return `${i === 0 ? "M" : "L"} ${x.toFixed(1)} ${y.toFixed(1)}`;
        }).join(" ");

        mapBase.appendChild(svgEl("path", {
            d: carpPath,
            fill: "none",
            stroke: "#2e6b2e",
            "stroke-width": "1.3",
            "stroke-dasharray": "2 6",
            opacity: "0.55",
            "stroke-linecap": "round"
        }));
    }

    function computeCurve(r, curveOffset) {
        const x1 = r.origin.x, y1 = r.origin.y;
        const x2 = r.dest.x, y2 = r.dest.y;
        const dx = x2 - x1, dy = y2 - y1;
        const len = Math.hypot(dx, dy) || 1;
        const nx = -dy / len, ny = dx / len;
        const mx = (x1 + x2) / 2 + nx * curveOffset;
        const my = (y1 + y2) / 2 + ny * curveOffset;

        const rStart = (r.origin.outbound.length + r.origin.inbound.length >= 5) ? 10 : 8;
        const rEnd = (r.dest.outbound.length + r.dest.inbound.length >= 5) ? 12.5 : 10.5;

        const t1x = mx - x1, t1y = my - y1, t1l = Math.hypot(t1x, t1y) || 1;
        const sx = x1 + (t1x / t1l) * rStart;
        const sy = y1 + (t1y / t1l) * rStart;

        const t2x = x2 - mx, t2y = y2 - my, t2l = Math.hypot(t2x, t2y) || 1;
        const ex = x2 - (t2x / t2l) * rEnd;
        const ey = y2 - (t2y / t2l) * rEnd;

        const bx = 0.25 * sx + 0.5 * mx + 0.25 * ex;
        const by = 0.25 * sy + 0.5 * my + 0.25 * ey;

        return {
            d: `M ${sx.toFixed(1)} ${sy.toFixed(1)} Q ${mx.toFixed(1)} ${my.toFixed(1)} ${ex.toFixed(1)} ${ey.toFixed(1)}`,
            bx,
            by
        };
    }

    function initNetwork(data) {
        const routesLayer = document.getElementById("routes-layer");
        const badgesLayer = document.getElementById("badges-layer");
        const stationsLayer = document.getElementById("stations-layer");
        const warningEl = document.getElementById("map-warning");

        const stationMap = new Map();
        const cityOccurrence = new Map();
        const unmappedStations = [];

        for (const s of data.stations) {
            const key = normalizeCity(s.city);
            const coords = CITY_COORDS[key];
            if (!coords) {
                unmappedStations.push(s);
                continue;
            }
            const count = cityOccurrence.get(key) || 0;
            cityOccurrence.set(key, count + 1);

            // Slight spiral offset if multiple stations exist in the same city
            const angle = count * 2.1;
            const jitter = count === 0 ? 0 : 0.09;
            const [x, y] = project(coords.lon + Math.cos(angle) * jitter, coords.lat + Math.sin(angle) * jitter);

            stationMap.set(s.id, {
                ...s,
                x,
                y,
                labelDx: coords.dx ?? 0,
                labelDy: coords.dy ?? -13,
                anchor: coords.anchor ?? "middle",
                outbound: [],
                inbound: []
            });
        }

        if (unmappedStations.length > 0) {
            const names = unmappedStations.map(s => `${s.name} (${s.city})`).join(", ");
            warningEl.textContent = `Unmapped station cities (add coordinates in route-map.js to plot): ${names}`;
            warningEl.style.display = "block";
        }

        // Index directed pairs to detect bidirectional corridors
        const pairSet = new Set(data.routes.map(r => `${r.originId}->${r.destinationId}`));

        const enrichedRoutes = [];
        for (const r of data.routes) {
            const origin = stationMap.get(r.originId);
            const dest = stationMap.get(r.destinationId);
            if (!origin || !dest) {
                continue;
            }
            const trips = r.trips || [];
            const statuses = new Set(trips.map(t => t.status));
            let primaryStatus = "Unscheduled";
            if (statuses.has("Active")) primaryStatus = "Active";
            else if (statuses.has("Planned")) primaryStatus = "Planned";
            else if (statuses.has("Completed")) primaryStatus = "Completed";

            const tickets = trips.reduce((acc, t) => acc + (t.tickets || 0), 0);
            const buses = [...new Set(trips.map(t => t.bus).filter(b => b && b !== "-"))];
            const isBidirectional = pairSet.has(`${r.destinationId}->${r.originId}`);
            const distPx = Math.hypot(dest.x - origin.x, dest.y - origin.y);
            const curveOffset = isBidirectional
                ? (distPx < 90 ? -28 : -24)
                : -14;

            const obj = {
                ...r,
                origin,
                dest,
                trips,
                primaryStatus,
                tickets,
                buses,
                curveOffset
            };
            origin.outbound.push(obj);
            dest.inbound.push(obj);
            enrichedRoutes.push(obj);
        }

        // Update filter button counts dynamically from live data
        const counts = { all: enrichedRoutes.length, Active: 0, Planned: 0, Completed: 0, Unscheduled: 0 };
        for (const r of enrichedRoutes) {
            counts[r.primaryStatus] = (counts[r.primaryStatus] || 0) + 1;
        }
        document.querySelectorAll("[data-count]").forEach(span => {
            const key = span.getAttribute("data-count");
            span.textContent = counts[key] ?? 0;
        });

        let activeFilter = "all";
        let showDistances = false;
        let pinned = null;
        let hovered = null;

        const routeEls = new Map();
        const badgeEls = new Map();
        const stationEls = new Map();

        // Render routes
        for (const r of enrichedRoutes) {
            const { d, bx, by } = computeCurve(r, r.curveOffset);
            const st = STATUS_STYLE[r.primaryStatus];

            const g = svgEl("g");
            const path = svgEl("path", {
                d,
                fill: "none",
                stroke: st.color,
                "stroke-width": st.width,
                "stroke-linecap": "round",
                "marker-end": st.marker,
                class: "route-path"
            });
            if (st.dash) path.setAttribute("stroke-dasharray", st.dash);

            const hit = svgEl("path", { d, class: "route-hit" });
            hit.addEventListener("mouseenter", () => { hovered = { type: "route", id: r.id }; updateView(); });
            hit.addEventListener("mouseleave", () => { if (hovered?.id === r.id) hovered = null; updateView(); });
            hit.addEventListener("click", (e) => {
                e.stopPropagation();
                pinned = (pinned?.type === "route" && pinned.id === r.id) ? null : { type: "route", id: r.id };
                updateView();
            });

            g.appendChild(path);
            g.appendChild(hit);
            routesLayer.appendChild(g);
            routeEls.set(r.id, { path, style: st });

            const labelText = `${Math.round(r.distance)} km`;
            const w = labelText.length * 6.5 + 10;
            const bg = svgEl("g", { class: "dist-badge", transform: `translate(${bx.toFixed(1)}, ${by.toFixed(1)})` });
            bg.appendChild(svgEl("rect", {
                x: (-w / 2).toFixed(1),
                y: -9,
                width: w.toFixed(1),
                height: 17,
                rx: 4,
                fill: "#051005",
                "fill-opacity": "0.92",
                stroke: "#235223",
                "stroke-width": "0.9"
            }));
            bg.appendChild(svgEl("text", {
                x: 0,
                y: 3.5,
                "text-anchor": "middle",
                "font-size": "11",
                fill: "#b2e6b2",
                "font-family": "'Courier New', monospace"
            }, labelText));
            badgesLayer.appendChild(bg);
            badgeEls.set(r.id, bg);
        }

        // Render stations
        for (const s of stationMap.values()) {
            const degree = s.outbound.length + s.inbound.length;
            const isHub = degree >= 5;
            const radius = isHub ? 6.8 : 5;

            const g = svgEl("g", { class: "station-group" });

            if (isHub) {
                g.appendChild(svgEl("circle", {
                    cx: s.x.toFixed(1),
                    cy: s.y.toFixed(1),
                    r: radius + 2,
                    fill: "none",
                    stroke: "#39ff14",
                    "stroke-width": "1.2",
                    class: "hub-pulse"
                }));
            }

            g.appendChild(svgEl("circle", {
                cx: s.x.toFixed(1),
                cy: s.y.toFixed(1),
                r: radius + 2.5,
                fill: "#051005",
                stroke: isHub ? "#39ff14" : "#ff9900",
                "stroke-width": isHub ? "1.7" : "1.2"
            }));

            const dot = svgEl("circle", {
                cx: s.x.toFixed(1),
                cy: s.y.toFixed(1),
                r: radius,
                fill: isHub ? "#39ff14" : "#ff9900",
                class: "station-dot"
            });
            g.appendChild(dot);

            g.appendChild(svgEl("text", {
                x: (s.x + s.labelDx).toFixed(1),
                y: (s.y + s.labelDy).toFixed(1),
                "text-anchor": s.anchor,
                "font-size": isHub ? "12.5" : "12",
                "font-weight": "700",
                "font-family": "'Courier New', monospace",
                stroke: "#051005",
                "stroke-width": "3.8",
                "stroke-linejoin": "round",
                fill: "none"
            }, s.city));

            g.appendChild(svgEl("text", {
                x: (s.x + s.labelDx).toFixed(1),
                y: (s.y + s.labelDy).toFixed(1),
                "text-anchor": s.anchor,
                "font-size": isHub ? "12.5" : "12",
                "font-weight": "700",
                "font-family": "'Courier New', monospace",
                fill: isHub ? "#e8ffe8" : "#d8ecd8"
            }, s.city));

            const hit = svgEl("circle", { cx: s.x.toFixed(1), cy: s.y.toFixed(1), r: 15, fill: "transparent" });
            hit.addEventListener("mouseenter", () => { hovered = { type: "station", id: s.id }; updateView(); });
            hit.addEventListener("mouseleave", () => { if (hovered?.id === s.id) hovered = null; updateView(); });
            hit.addEventListener("click", (e) => {
                e.stopPropagation();
                pinned = (pinned?.type === "station" && pinned.id === s.id) ? null : { type: "station", id: s.id };
                updateView();
            });

            g.appendChild(hit);
            stationsLayer.appendChild(g);
            stationEls.set(s.id, { g, dot, radius });
        }

        // Controls wiring
        document.getElementById("bg-catcher").addEventListener("click", () => {
            if (pinned) { pinned = null; updateView(); }
        });

        const filterBtns = document.querySelectorAll("#filter-bar button");
        filterBtns.forEach(btn => {
            btn.addEventListener("click", () => {
                activeFilter = btn.getAttribute("data-filter");
                pinned = null;
                updateView();
            });
        });

        const toggleDistBtn = document.getElementById("toggle-dist");
        const distState = document.getElementById("dist-state");
        toggleDistBtn.addEventListener("click", () => {
            showDistances = !showDistances;
            distState.textContent = showDistances ? "ON" : "OFF";
            toggleDistBtn.classList.toggle("active", showDistances);
            updateView();
        });

        const resetBtn = document.getElementById("reset-btn");
        resetBtn.addEventListener("click", () => {
            activeFilter = "all";
            pinned = null;
            hovered = null;
            updateView();
        });

        function routeMatches(r) {
            return activeFilter === "all" || r.primaryStatus === activeFilter;
        }

        function updateTelemetry(focus) {
            const mainEl = document.getElementById("telemetry-main");
            const metaEl = document.getElementById("telemetry-meta");

            if (!focus) {
                const visible = enrichedRoutes.filter(routeMatches);
                const totalKm = Math.round(visible.reduce((acc, r) => acc + r.distance, 0));
                const totalTrips = visible.reduce((acc, r) => acc + r.trips.length, 0);
                mainEl.innerHTML = `<strong>SYS_NET // ROMANIA</strong> <span class="telemetry-muted">Click or hover any route or station to inspect</span>`;
                metaEl.textContent = `${stationMap.size} STATIONS · ${visible.length} ROUTES · ${totalKm.toLocaleString()} KM · ${totalTrips} TRIPS`;
                return;
            }

            if (focus.type === "route") {
                const r = enrichedRoutes.find(x => x.id === focus.id);
                const st = STATUS_STYLE[r.primaryStatus];
                const tripText = r.trips.length
                    ? r.trips.map(t => `${t.status} (${(t.startTime || "").slice(0, 10)})`).join(", ")
                    : "No trips scheduled";
                const busText = r.buses.length ? ` · Buses: ${r.buses.join(", ")}` : "";
                mainEl.innerHTML = `
                    <span class="switch-led" style="background:${st.color}"></span>
                    <strong>${escapeHtml(r.origin.name)} &rarr; ${escapeHtml(r.dest.name)}</strong>
                    <span class="telemetry-muted">(${escapeHtml(r.origin.city)} &rarr; ${escapeHtml(r.dest.city)})</span>
                    <span class="telemetry-muted">&middot; ${escapeHtml(tripText)}${escapeHtml(busText)}</span>
                `;
                metaEl.innerHTML = `
                    <span>${Math.round(r.distance)} KM &middot; ${r.trips.length} TRIP${r.trips.length === 1 ? "" : "S"} &middot; ${r.tickets} TICKET${r.tickets === 1 ? "" : "S"}</span>
                    <a class="telemetry-link" href="/route/${encodeURIComponent(r.id)}">Open Route &rarr;</a>
                `;
                return;
            }

            if (focus.type === "station") {
                const s = stationMap.get(focus.id);
                const outCities = [...new Set(s.outbound.map(r => r.dest.city))];
                const inCities = [...new Set(s.inbound.map(r => r.origin.city))];
                const parts = [];
                if (outCities.length) parts.push(`Out &rarr; ${outCities.map(escapeHtml).join(", ")}`);
                if (inCities.length) parts.push(`In &larr; ${inCities.map(escapeHtml).join(", ")}`);
                mainEl.innerHTML = `
                    <strong>${escapeHtml(s.name)}</strong>
                    <span class="telemetry-muted">(${escapeHtml(s.city)})</span>
                    <span class="telemetry-muted">&middot; ${parts.length ? parts.join(" &middot; ") : "No connected routes"}</span>
                `;
                metaEl.innerHTML = `
                    <span>${s.outbound.length} OUT &middot; ${s.inbound.length} IN</span>
                    <a class="telemetry-link" href="/bus-station/${encodeURIComponent(s.id)}">Open Station &rarr;</a>
                `;
            }
        }

        function updateView() {
            filterBtns.forEach(btn => {
                btn.classList.toggle("active", btn.getAttribute("data-filter") === activeFilter);
            });
            resetBtn.classList.toggle("hidden", !pinned && activeFilter === "all");

            const focus = hovered || pinned;
            const hiRoutes = new Set();
            const hiStations = new Set();

            if (focus?.type === "route") {
                const r = enrichedRoutes.find(x => x.id === focus.id);
                if (r) {
                    hiRoutes.add(r.id);
                    hiStations.add(r.originId);
                    hiStations.add(r.destinationId);
                }
            } else if (focus?.type === "station") {
                hiStations.add(focus.id);
                for (const r of enrichedRoutes) {
                    if (routeMatches(r) && (r.originId === focus.id || r.destinationId === focus.id)) {
                        hiRoutes.add(r.id);
                        hiStations.add(r.originId);
                        hiStations.add(r.destinationId);
                    }
                }
            }

            for (const r of enrichedRoutes) {
                const { path, style } = routeEls.get(r.id);
                const badge = badgeEls.get(r.id);
                if (!routeMatches(r)) {
                    path.setAttribute("opacity", "0.08");
                    path.setAttribute("stroke-width", style.width);
                    badge.setAttribute("opacity", "0");
                    continue;
                }
                if (focus) {
                    const isHi = hiRoutes.has(r.id);
                    path.setAttribute("opacity", isHi ? "1" : "0.14");
                    path.setAttribute("stroke-width", isHi ? (style.width + 1.4) : style.width);
                    badge.setAttribute("opacity", isHi ? "1" : (showDistances ? "0.15" : "0"));
                } else {
                    path.setAttribute("opacity", r.primaryStatus === "Unscheduled" ? "0.65" : "0.9");
                    path.setAttribute("stroke-width", style.width);
                    badge.setAttribute("opacity", showDistances ? "0.95" : "0");
                }
            }

            for (const s of stationMap.values()) {
                const { g, dot, radius } = stationEls.get(s.id);
                if (focus) {
                    const isHi = hiStations.has(s.id);
                    g.setAttribute("opacity", isHi ? "1" : "0.28");
                    dot.setAttribute("r", isHi ? (radius + 1.5) : radius);
                } else {
                    const hasVisible = enrichedRoutes.some(r => routeMatches(r) && (r.originId === s.id || r.destinationId === s.id));
                    g.setAttribute("opacity", hasVisible ? "1" : "0.35");
                    dot.setAttribute("r", radius);
                }
            }

            updateTelemetry(focus);
        }

        updateView();
    }

    renderBaseMap();

    fetch("/route-map/data")
        .then(res => {
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            return res.json();
        })
        .then(initNetwork)
        .catch(err => {
            const mainEl = document.getElementById("telemetry-main");
            mainEl.textContent = `Failed to load route network data: ${err.message}`;
        });
})();
