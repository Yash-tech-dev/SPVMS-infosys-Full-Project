

// import { useEffect, useState } from 'react';
// import AuthService from '../services/authService';
// import axios from 'axios';
// import jsPDF from 'jspdf';
// import autoTable from 'jspdf-autotable';

// const PurchaseOrder = () => {
//     const [user] = useState(AuthService.getCurrentUser());
//     const [orders, setOrders] = useState([]);


//     const resolveRequestorName = (po) => {
//         const prCreator = po?.purchaseRequest?.createdByUsername;
//         if (prCreator && String(prCreator).trim()) {
//             return String(prCreator).trim();
//         }
//         if (po?.createdByUsername && String(po.createdByUsername).trim()) {
//             return String(po.createdByUsername).trim();
//         }
//         return 'N/A';
//     };

//     useEffect(() => {
//         const fetchPOs = async () => {
//             if (!user?.token) return;
//             try {
//                 const config = { headers: { Authorization: `Bearer ${user.token}` } };
//                 const res = await axios.get((process.env.REACT_APP_API_URL || "http://localhost:8082") + "/api/po/all", config); 
//                 setOrders(res.data);
//             } catch (err) { 
//                 console.error("Error fetching POs", err); 
//             }
//         };
//         fetchPOs();
//     }, [user]);

//     // --- WORKING METHOD 1: Individual PDF (Fixed with Time) ---
//     const generatePDF = (po) => {
//         const doc = new jsPDF();
//         const vendor = po.purchaseRequest?.vendor || {};
//         const item = po.purchaseRequest?.items?.[0] || {};
//         const requestorName = resolveRequestorName(po);

//         // TIME LOGIC:
//         const now = new Date();
//         const formattedDate = now.toLocaleDateString();
//         const formattedTime = now.toLocaleTimeString(); // HH:MM:SS format

//         // Header Section
//         doc.setFontSize(18);
//         doc.text("PURCHASE ORDER", 105, 15, { align: "center" });
        
//         doc.setFontSize(10);
//         doc.text(`PO Number: PO-CONF-${po.id}`, 14, 25);
//         doc.text(`Source: ${po.purchaseRequest ? `PR-${po.purchaseRequest.id}` : 'Direct Order'}`, 14, 30);
//         // Date aur Time dono yahan print honge
//         doc.text(`Generated On: ${formattedDate} ${formattedTime}`, 14, 35);

//         // Body Table (Aapka existing layout)
//         autoTable(doc, {
//             startY: 45,
//             head: [['Field Description', 'Details']],
//             body: [
//                 ["PO Reference", `PO-CONF-${po.id}`],
//                 ["Source PR", po.purchaseRequest ? `PR-${po.purchaseRequest.id}` : 'Direct PO'],
//                 ["Requested By (PR)", requestorName],
//                 ["Status", po.status || "OFFICIAL_PO"],
//                 ["Total Amount", `INR ${po.totalAmount || '0'}`],
//                 ["---", "---"],

//                 ["Item Name", item.itemName || 'N/A'],
//                 ["Item Description", po.purchaseRequest?.description || 'N/A'],
//                 ["Quantity", item.quantity || '0'],
//                 ["Unit Price", `INR ${item.unitPrice || '0'}`],
//                 ["---", "---"],
//                 ["Vendor Company", vendor.companyName || 'N/A'],
//                 ["Vendor Name", vendor.username || 'N/A'],
//                 ["Vendor Contact", vendor.mobileNo || 'N/A'],
//                 ["Vendor Email", vendor.email || 'N/A'],
//                 ["Vendor Address", vendor.address || 'N/A']
//             ],
//             theme: 'grid',
//             headStyles: { fillColor: [22, 160, 133] },
//             columnStyles: { 0: { fontStyle: 'bold' } }
//         });

//         doc.save(`PO_CONF_${po.id}.pdf`);
//     };

//     // --- WORKING METHOD 2: Whole Report (Fixed with Time) ---
//     const downloadWholeReport = () => {
//         const doc = new jsPDF('l', 'mm', 'a4'); 
        
//         // TIME LOGIC:
//         const now = new Date();
//         const timestamp = `${now.toLocaleDateString()} ${now.toLocaleTimeString()}`;

//         doc.text("WHOLE PURCHASE ORDER SUMMARY", 149, 15, { align: "center" });
//         doc.setFontSize(10);
//         doc.text(`Report Generated: ${timestamp}`, 14, 20); // Time add kiya summary ke header mein

//         const tableColumn = ["PO No", "Vendor", "Item Name", "Qty", "Unit Price", "Total", "Status"];
//         const tableRows = orders.map(po => {
//             const item = po.purchaseRequest?.items?.[0] || {};
//             return [
//                 `PO-CONF-${po.id}`,
//                 po.purchaseRequest?.vendor?.companyName || 'N/A',
//                 item.itemName || 'N/A',
//                 item.quantity || '0',
//                 `INR ${item.unitPrice || '0'}`,
//                 `INR ${po.totalAmount || '0'}`,
//                 po.status || "OFFICIAL"
//             ];
//         });

//         autoTable(doc, {
//             startY: 25,
//             head: [tableColumn],
//             body: tableRows,
//             theme: 'striped',
//             headStyles: { fillColor: [44, 62, 80] }
//         });

//         doc.save("Whole_PO_Report.pdf");
//     };

//     return (
//         <div style={{ padding: '20px', fontFamily: 'Arial, sans-serif' }}>
//             <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
//                 <h2 style={{ color: '#2c3e50' }}>Purchase Orders (Confirmed)</h2>
//                 <div style={{ display: 'flex', gap: '10px' }}>
//                     <button onClick={downloadWholeReport} style={wholeReportBtnStyle}>
//                         📊 Download Whole Report
//                     </button>
//                     <button onClick={() => window.location.href="/dashboard"} style={backBtnStyle}>
//                         Back to Dashboard
//                     </button>
//                 </div>
//             </div>
//             <hr style={{ margin: '20px 0', opacity: '0.3' }} />
            
//             <table border="1" width="100%" cellPadding="12" style={tableStyle}>
//                 <thead>
//                     <tr style={{ background: '#16a085', color: 'white' }}>
//                         <th>PO Number</th>
//                         <th>Vendor Ref</th>
//                         <th>Item Details</th>
//                         <th>Qty</th>
//                         <th>Unit Price</th>
//                         <th>Total</th>
//                         <th>Action</th>
//                     </tr>
//                 </thead>
//                 <tbody>
//                     {orders.length > 0 ? orders.map((po) => {
//                         const item = po.purchaseRequest?.items?.[0] || {};
//                         return (
//                             <tr key={po.id} style={{ borderBottom: '1px solid #ddd' }}>
//                                 <td><strong>PO-CONF-{po.id}</strong></td>
//                                 <td>{po.purchaseRequest?.vendor?.companyName || 'N/A'}</td>
//                                 <td>
//                                     <strong>{item.itemName || 'N/A'}</strong><br/>
//                                     <small>{po.purchaseRequest?.description || ''}</small>
//                                 </td>
//                                 <td>{item.quantity || 0}</td>
//                                 <td>₹{item.unitPrice || 0}</td>
//                                 <td style={{ fontWeight: 'bold' }}>₹{po.totalAmount}</td>
//                                 <td>
//                                     <button onClick={() => generatePDF(po)} style={downloadBtnStyle}>
//                                         Download PDF
//                                     </button>
//                                 </td>
//                             </tr>
//                         );
//                     }) : (
//                         <tr><td colSpan="7" style={{ textAlign: 'center' }}>No Data Found</td></tr>
//                     )}
//                 </tbody>
//             </table>
//         </div>
//     );
// };

// // Styles remain unchanged
// const tableStyle = { borderCollapse: 'collapse', textAlign: 'left', borderRadius: '8px', overflow: 'hidden' };
// const backBtnStyle = { padding: '10px 20px', cursor: 'pointer', backgroundColor: '#ecf0f1', border: '1px solid #bdc3c7', borderRadius: '4px' };
// const wholeReportBtnStyle = { padding: '10px 20px', cursor: 'pointer', backgroundColor: '#2c3e50', color: 'white', border: 'none', borderRadius: '4px' };
// const downloadBtnStyle = { backgroundColor: '#3498db', color: 'white', border: 'none', padding: '8px 12px', borderRadius: '4px', cursor: 'pointer' };

// export default PurchaseOrder;





import { useEffect, useState } from 'react';
import AuthService from '../services/authService';
import axios from 'axios';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';

const PurchaseOrder = () => {
    const [user] = useState(AuthService.getCurrentUser());
    const [orders, setOrders] = useState([]);

    // Requestor name nikalne ka helper (PR creator -> PO creator -> fallback 'N/A')
    const resolveRequestorName = (po) => {
        const prCreator = po?.purchaseRequest?.createdByUsername;
        if (prCreator && String(prCreator).trim()) {
            return String(prCreator).trim();
        }
        if (po?.createdByUsername && String(po.createdByUsername).trim()) {
            return String(po.createdByUsername).trim();
        }
        return 'N/A';
    };

    useEffect(() => {
        const fetchPOs = async () => {
            if (!user?.token) return;
            try {
                const config = { headers: { Authorization: `Bearer ${user.token}` } };
                const res = await axios.get((process.env.REACT_APP_API_URL || "http://localhost:8082") + "/api/po/all", config); 
                setOrders(res.data);
            } catch (err) { 
                console.error("Error fetching POs", err); 
            }
        };
        fetchPOs();
    }, [user]);

    // --- WORKING METHOD 1: Individual PDF (Fixed with Time + Requestor Name) ---
    const generatePDF = (po) => {
        const doc = new jsPDF();
        const vendor = po.purchaseRequest?.vendor || {};
        const item = po.purchaseRequest?.items?.[0] || {};
        const requestorName = resolveRequestorName(po);

        // TIME LOGIC:
        const now = new Date();
        const formattedDate = now.toLocaleDateString();
        const formattedTime = now.toLocaleTimeString(); // HH:MM:SS format

        // Header Section
        doc.setFontSize(18);
        doc.text("PURCHASE ORDER", 105, 15, { align: "center" });
        
        doc.setFontSize(10);
        doc.text(`PO Number: PO-CONF-${po.id}`, 14, 25);
        doc.text(`Source: ${po.purchaseRequest ? `PR-${po.purchaseRequest.id}` : 'Direct Order'}`, 14, 30);
        doc.text(`Requested By: ${requestorName}`, 14, 35);
        doc.text(`Generated On: ${formattedDate} ${formattedTime}`, 14, 40);

        // Body Table (Aapka existing layout + Requested By row)
        autoTable(doc, {
            startY: 48,
            head: [['Field Description', 'Details']],
            body: [
                ["PO Reference", `PO-CONF-${po.id}`],
                ["Source PR", po.purchaseRequest ? `PR-${po.purchaseRequest.id}` : 'Direct PO'],
                ["Requested By (PR)", requestorName],
                ["Status", po.status || "OFFICIAL_PO"],
                ["Total Amount", `INR ${po.totalAmount || '0'}`],
                ["---", "---"],
                ["Item Name", item.itemName || 'N/A'],
                ["Item Description", po.purchaseRequest?.description || 'N/A'],
                ["Quantity", item.quantity || '0'],
                ["Unit Price", `INR ${item.unitPrice || '0'}`],
                ["---", "---"],
                ["Vendor Company", vendor.companyName || 'N/A'],
                ["Vendor Name", vendor.username || 'N/A'],
                ["Vendor Contact", vendor.mobileNo || 'N/A'],
                ["Vendor Email", vendor.email || 'N/A'],
                ["Vendor Address", vendor.address || 'N/A']
            ],
            theme: 'grid',
            headStyles: { fillColor: [22, 160, 133] },
            columnStyles: { 0: { fontStyle: 'bold' } }
        });

        doc.save(`PO_CONF_${po.id}.pdf`);
    };

    // --- WORKING METHOD 2: Whole Report (Fixed with Time) ---
    const downloadWholeReport = () => {
        const doc = new jsPDF('l', 'mm', 'a4'); 
        
        // TIME LOGIC:
        const now = new Date();
        const timestamp = `${now.toLocaleDateString()} ${now.toLocaleTimeString()}`;

        doc.text("WHOLE PURCHASE ORDER SUMMARY", 149, 15, { align: "center" });
        doc.setFontSize(10);
        doc.text(`Report Generated: ${timestamp}`, 14, 20);

        const tableColumn = ["PO No", "Vendor", "Item Name", "Qty", "Unit Price", "Total", "Status"];
        const tableRows = orders.map(po => {
            const item = po.purchaseRequest?.items?.[0] || {};
            return [
                `PO-CONF-${po.id}`,
                po.purchaseRequest?.vendor?.companyName || 'N/A',
                item.itemName || 'N/A',
                item.quantity || '0',
                `INR ${item.unitPrice || '0'}`,
                `INR ${po.totalAmount || '0'}`,
                po.status || "OFFICIAL"
            ];
        });

        autoTable(doc, {
            startY: 25,
            head: [tableColumn],
            body: tableRows,
            theme: 'striped',
            headStyles: { fillColor: [44, 62, 80] }
        });

        doc.save("Whole_PO_Report.pdf");
    };

    return (
        <div style={{ padding: '20px', fontFamily: 'Arial, sans-serif' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h2 style={{ color: '#2c3e50' }}>Purchase Orders (Confirmed)</h2>
                <div style={{ display: 'flex', gap: '10px' }}>
                    <button onClick={downloadWholeReport} style={wholeReportBtnStyle}>
                        📊 Download Whole Report
                    </button>
                    <button onClick={() => window.location.href="/dashboard"} style={backBtnStyle}>
                        Back to Dashboard
                    </button>
                </div>
            </div>
            <hr style={{ margin: '20px 0', opacity: '0.3' }} />
            
            <table border="1" width="100%" cellPadding="12" style={tableStyle}>
                <thead>
                    <tr style={{ background: '#16a085', color: 'white' }}>
                        <th>PO Number</th>
                        <th>Vendor Ref</th>
                        <th>Item Details</th>
                        <th>Qty</th>
                        <th>Unit Price</th>
                        <th>Total</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    {orders.length > 0 ? orders.map((po) => {
                        const item = po.purchaseRequest?.items?.[0] || {};
                        return (
                            <tr key={po.id} style={{ borderBottom: '1px solid #ddd' }}>
                                <td><strong>PO-CONF-{po.id}</strong></td>
                                <td>{po.purchaseRequest?.vendor?.companyName || 'N/A'}</td>
                                <td>
                                    <strong>{item.itemName || 'N/A'}</strong><br/>
                                    <small>{po.purchaseRequest?.description || ''}</small>
                                </td>
                                <td>{item.quantity || 0}</td>
                                <td>₹{item.unitPrice || 0}</td>
                                <td style={{ fontWeight: 'bold' }}>₹{po.totalAmount}</td>
                                <td>
                                    <button onClick={() => generatePDF(po)} style={downloadBtnStyle}>
                                        Download PDF
                                    </button>
                                </td>
                            </tr>
                        );
                    }) : (
                        <tr><td colSpan="7" style={{ textAlign: 'center' }}>No Data Found</td></tr>
                    )}
                </tbody>
            </table>
        </div>
    );
};

// Styles remain unchanged
const tableStyle = { borderCollapse: 'collapse', textAlign: 'left', borderRadius: '8px', overflow: 'hidden' };
const backBtnStyle = { padding: '10px 20px', cursor: 'pointer', backgroundColor: '#ecf0f1', border: '1px solid #bdc3c7', borderRadius: '4px' };
const wholeReportBtnStyle = { padding: '10px 20px', cursor: 'pointer', backgroundColor: '#2c3e50', color: 'white', border: 'none', borderRadius: '4px' };
const downloadBtnStyle = { backgroundColor: '#3498db', color: 'white', border: 'none', padding: '8px 12px', borderRadius: '4px', cursor: 'pointer' };

export default PurchaseOrder;