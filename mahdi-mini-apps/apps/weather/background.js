// Runs with Sky closed (MAHDI background task): every hour, warn when rain is likely in the next 3 hours.
MAHDI.background.on('rain-check', async (task) => {
  await import('/shared.js'); // defines globalThis.Sky (weather codes, forecast URL)
  const cities = MAHDI.storage.get('cities', []);
  if (!cities.length || MAHDI.storage.get('rainAlerts', true) === false) return;
  const city = cities[0];
  const data = await (await fetch(Sky.url(city, MAHDI.storage.get('units', 'metric')))).json();
  localStorage.setItem('cache:' + city.id, JSON.stringify({ at: Date.now(), data }));
  const p = Sky.rainSoon(data, 3);
  MAHDI.storage.set('lastCheck', { at: Date.now(), city: city.name, rain: p, reason: task.reason });
  if (p >= 60) {
    await MAHDI.notify.show({ title: `☔ Rain likely in ${city.name}`, body: `${p}% chance of rain in the next 3 hours. Take an umbrella.`, tag: 'rain' });
  }
});
