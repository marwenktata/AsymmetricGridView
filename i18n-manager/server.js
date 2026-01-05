const express = require('express');
const bodyParser = require('body-parser');
const fs = require('fs');
const path = require('path');
const xml2js = require('xml2js');
const { flatten, unflatten } = require('flat');

const app = express();
const PORT = 3000;

app.set('view engine', 'ejs');
app.set('views', path.join(__dirname, 'views'));
app.use(bodyParser.json());
app.use(bodyParser.urlencoded({ extended: true }));

app.get('/', (req, res) => {
    res.render('index');
});

app.post('/load', (req, res) => {
    let filePath = req.body.filePath;
    if (!filePath) {
        return res.status(400).json({ error: 'File path is required' });
    }

    // Resolve path. Assume user might provide relative path to repo root or absolute.
    // We can try to handle both.
    // If it starts with /, use it as is.
    // If not, resolve it relative to the process cwd (which is i18n-manager), so ../ means repo root.

    // Better yet, just use path.resolve() which resolves against cwd.
    // If user wants to access repo root file, they should use ../...
    filePath = path.resolve(process.cwd(), filePath);

    if (!fs.existsSync(filePath)) {
        return res.status(404).json({ error: 'File not found at ' + filePath });
    }

    const ext = path.extname(filePath).toLowerCase();
    fs.readFile(filePath, 'utf8', (err, data) => {
        if (err) return res.status(500).json({ error: 'Error reading file' });

        if (ext === '.json') {
            try {
                const jsonData = JSON.parse(data);
                const flattenedData = flatten(jsonData);
                // Convert to array of {key, value}
                const result = Object.keys(flattenedData).map(k => ({ key: k, value: flattenedData[k] }));
                res.json({ data: result, type: 'json' });
            } catch (e) {
                console.error(e);
                res.status(500).json({ error: 'Invalid JSON', details: e.message });
            }
        } else if (ext === '.xml') {
            xml2js.parseString(data, (err, result) => {
                if (err) return res.status(500).json({ error: 'Invalid XML' });

                try {
                    // Check if it's Android resources format
                    if (result.resources && result.resources.string) {
                        const strings = result.resources.string;
                        const tableData = strings.map(s => ({
                            key: s.$.name,
                            value: s._
                        }));
                        res.json({ data: tableData, type: 'xml' });
                    } else {
                         // Fallback or error?
                         // If it's just <resources></resources> with no strings, that's valid too.
                         if (result.resources && !result.resources.string) {
                             res.json({ data: [], type: 'xml' });
                         } else {
                            res.status(500).json({ error: 'Unexpected XML structure. Expected Android strings.xml format.' });
                         }
                    }
                } catch (e) {
                     res.status(500).json({ error: 'Error parsing XML structure' });
                }
            });
        } else {
            res.status(400).json({ error: 'Unsupported file extension. Use .json or .xml' });
        }
    });
});

app.post('/save', (req, res) => {
    let { filePath, data, type } = req.body;
    // data is expected to be array of {key, value}

    filePath = path.resolve(process.cwd(), filePath);

    if (!fs.existsSync(filePath)) {
         return res.status(404).json({ error: 'File not found' });
    }

    if (type === 'json') {
        const jsonObject = {};
        data.forEach(item => {
            jsonObject[item.key] = item.value;
        });
        const unflattenedData = unflatten(jsonObject);
        fs.writeFile(filePath, JSON.stringify(unflattenedData, null, 2), (err) => {
            if (err) return res.status(500).json({ error: 'Error writing file' });
            res.json({ success: true });
        });
    } else if (type === 'xml') {
        const xmlObj = {
            resources: {
                string: data.map(item => ({
                    $: { name: item.key },
                    _: item.value
                }))
            }
        };

        const builder = new xml2js.Builder({ headless: false });

        try {
            const xml = builder.buildObject(xmlObj);
            fs.writeFile(filePath, xml, (err) => {
                if (err) return res.status(500).json({ error: 'Error writing file' });
                res.json({ success: true });
            });
        } catch (e) {
             res.status(500).json({ error: 'Error building XML' });
        }
    } else {
        res.status(400).json({ error: 'Unknown type' });
    }
});

app.listen(PORT, () => {
    console.log(`Server running at http://localhost:${PORT}`);
});
