import os

fastlane_data = {
    'hi-IN': {
        'title': 'BoxMetric: Dim Ruler',
        'short': 'Snap parcel near a standard card to lock exact dimensions and dim weight.',
        'full': 'BoxMetric offers calibrated 4-corner planar homography card calibration and interactive 3D box unfold simulation.\n\nKey Features:\n• CameraX 4-corner planar homography calibration\n• USPS, UPS/FedEx & International matrix\n• 3D isometric box unfold & height-trim simulator\n• Quick settings tile & glance widget\n• CSV export & Gemini 2.5 Flash table packer.\n\nPublished by Northfield Software LTD.',
        'changelog': 'Initial release of BoxMetric.'
    },
    'id': {
        'title': 'BoxMetric: Dim Ruler',
        'short': 'Letakkan paket di sebelah kartu standar untuk mengunci ukuran akurat.',
        'full': 'BoxMetric menggantikan penggaris ARCore dengan kalibrator kartu homografi planar 4 sudut, ditambah simulator lipatan isometrik 3D interaktif.\n\nFitur Utama:\n• Kalibrator optik CameraX\n• Matriks berat dimensi USPS, UPS/FedEx & Intl\n• Simulator pemotongan kotak 3D\n• Widget Glance & Tombol Pengaturan Cepat\n• Ekspor CSV & Gemini 2.5 Flash Packer.\n\nDipublikasikan oleh Northfield Software LTD.',
        'changelog': 'Rilis perdana BoxMetric.'
    }
}

base_dir = r'D:\App Factory\apps\box-metric\fastlane\metadata\android'

for locale, content in fastlane_data.items():
    loc_dir = os.path.join(base_dir, locale)
    changelog_dir = os.path.join(loc_dir, 'changelogs')
    os.makedirs(changelog_dir, exist_ok=True)
    
    with open(os.path.join(loc_dir, 'title.txt'), 'w', encoding='utf-8') as f:
        f.write(content['title'])
    with open(os.path.join(loc_dir, 'short_description.txt'), 'w', encoding='utf-8') as f:
        f.write(content['short'])
    with open(os.path.join(loc_dir, 'full_description.txt'), 'w', encoding='utf-8') as f:
        f.write(content['full'])
    with open(os.path.join(changelog_dir, '10000.txt'), 'w', encoding='utf-8') as f:
        f.write(content['changelog'])

print("Adjusted hi-IN and id fastlane metadata successfully!")
