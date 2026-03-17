from flask import Flask, jsonify
from flask_cors import CORS
import fastf1
import os
import requests
from fastf1.ergast import Ergast
from datetime import datetime


app = Flask(__name__)
CORS(app)

cache_dir = './cache'
os.makedirs(cache_dir, exist_ok=True)
fastf1.Cache.enable_cache(cache_dir)

@app.route('/calendar/<int:year>')
def get_calendar(year):
    schedule = fastf1.get_event_schedule(year)
    races = []
    for _, event in schedule.iterrows():
        races.append({
            'round': int(event['RoundNumber']),
            'raceName': event['EventName'],
            'circuit': event['Location'],
            'country': event['Country'],
            'date': str(event['EventDate'].date()),
            'flag': get_flag(event['Country'])
        })
    return jsonify(races)

def get_flag(country):
    flags = {
        'Australia': '🇦🇺', 'Bahrain': '🇧🇭', 'Saudi Arabia': '🇸🇦',
        'Japan': '🇯🇵', 'China': '🇨🇳', 'United States': '🇺🇸',
        'Italy': '🇮🇹', 'Monaco': '🇲🇨', 'Canada': '🇨🇦',
        'Spain': '🇪🇸', 'Austria': '🇦🇹', 'United Kingdom': '🇬🇧',
        'Hungary': '🇭🇺', 'Belgium': '🇧🇪', 'Netherlands': '🇳🇱',
        'Singapore': '🇸🇬', 'Azerbaijan': '🇦🇿', 'Mexico': '🇲🇽',
        'Brazil': '🇧🇷', 'UAE': '🇦🇪', 'Qatar': '🇶🇦',
        'Las Vegas': '🇺🇸', 'Miami': '🇺🇸', 'Abu Dhabi': '🇦🇪'
    }
    return flags.get(country, '🏁')

@app.route('/standings/drivers/<int:year>')
def get_driver_standings(year):
    today = datetime.now()
    schedule = fastf1.get_event_schedule(year)
    past_races = schedule[schedule['EventDate'] < today]
    last_race = int(past_races.iloc[-1]['RoundNumber'])

    url = f"https://api.jolpi.ca/ergast/f1/{year}/{last_race}/driverStandings"
    response = requests.get(url)
    data = response.json()
    standings = data['MRData']['StandingsTable']['StandingsLists'][0]['DriverStandings']

    result = []
    for s in standings:
        position = s.get('position', '-')
        result.append({
            'position': position,
            'driver': s['Driver']['familyName'],
            'firstName': s['Driver']['givenName'],
            'code': s['Driver']['code'],
            'points': s['points'],
            'team': s['Constructors'][0]['name']
        })
    return jsonify(result)
 

@app.route('/drivers/<int:year>')
def get_drivers(year):
    schedule = fastf1.get_event_schedule(year)

    first_round = schedule[schedule['RoundNumber'] > 0].iloc[0]
    session = fastf1.get_session(year, int(first_round['RoundNumber']), 'R')
    session.load(telemetry=False, weather=False, messages=False)
    
    drivers = []
    for drv in session.drivers:
        driver_info = session.get_driver(drv)
        drivers.append({
            'code': driver_info['Abbreviation'],
            'firstName': driver_info['FirstName'],
            'lastName': driver_info['LastName'],
            'team': driver_info['TeamName'],
            'teamColor': '#' + driver_info['TeamColor'] if driver_info['TeamColor'] else '#ffffff',
            'number': driver_info['DriverNumber']
        })
    
    return jsonify(drivers)

@app.route('/circuits')
def get_circuits():
    from fastf1.ergast import Ergast
    ergast = Ergast()
    circuits_df = ergast.get_circuits(season=2026)
    
    circuits = []
    for _, row in circuits_df.iterrows():
        circuits.append({
            'name': row['circuitName'],
            'country': row['country'],
            'lat': float(row['lat']),
            'lng': float(row['long']),
            'flag': get_flag(row['country'])
        })
    
    return jsonify(circuits)

@app.route('/race/<int:year>/<int:round>/results')
def get_race_results(year, round):
    session = fastf1.get_session(year, round, 'R')
    session.load(telemetry=False, weather=False, messages=False)
    fastest_lap = format_laptime(session.laps.pick_fastest()['LapTime'].total_seconds())
    fl_driver = session.laps.pick_fastest()['Driver']

    results = []
    for _, row in session.results.iterrows():
        results.append({
            'position': str(int(row['Position'])),
            'code': row['Abbreviation'],
            'firstName': row['FirstName'],
            'lastName': row['LastName'],
            'team': row['TeamName'],
            'teamColor': '#' + row['TeamColor'] if row['TeamColor'] else '#ffffff',
            'points': str(row['Points']),
            'status': row['Status'],
            'fastest_lap': f'{fastest_lap} - {fl_driver}'
        })
    
    return jsonify(results)

def format_laptime(seconds):
    minutes = int(seconds // 60)
    secs = int(seconds % 60)
    millis = int((seconds % 1) * 1000)

    return f"{minutes}:{secs:02d}.{millis:03d}" 

@app.route('/race/<int:year>/<int:round>/laps')
def get_race_laps(year, round):
    session = fastf1.get_session(year, round, 'R')
    session.load(telemetry=False, weather=False, messages=False)
    
    drivers = session.drivers[:5]
    laps_data = {}
    
    for drv in drivers:
        driver_laps = session.laps.pick_drivers(drv)
        code = session.get_driver(drv)['Abbreviation']
        team_color = session.get_driver(drv)['TeamColor']
        laps = []
        for _, lap in driver_laps.iterrows():
            if lap['LapTime'] is not None and str(lap['LapTime']) != 'NaT':
                laps.append({
                    'lapNumber': int(lap['LapNumber']),
                    'lapTime': lap['LapTime'].total_seconds()
                })
        laps_data[code] = {
            'laps': laps,
            'teamColor': '#' + team_color if team_color else '#ffffff'
        }
    
    return jsonify(laps_data)

@app.route('/next_race')
def get_next_race():
    import datetime
    schedule = fastf1.get_event_schedule(2026)
    today = datetime.datetime.now()
    
    upcoming = schedule[schedule['EventDate'] > today]
    
    if upcoming.empty:
        return jsonify({'error': 'No upcoming races'})
    
    next_race = upcoming.iloc[0]
    
    return jsonify({
        'round': int(next_race['RoundNumber']),
        'raceName': next_race['EventName'],
        'circuit': next_race['Location'],
        'country': next_race['Country'],
        'date': str(next_race['EventDate'].date()),
        'flag': get_flag(next_race['Country'])
    })

if __name__ == '__main__':
    app.run(debug=True, host='0.0.0.0', port=5000)